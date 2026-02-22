package com.example.Gmex.Service.Impl;

import com.example.Gmex.Configuration.EthSyncProperties;
import com.example.Gmex.Entity.EthBlock;
import com.example.Gmex.Entity.EthLog;
import com.example.Gmex.Entity.EthTransaction;
import com.example.Gmex.Repository.EthBlockRepository;
import com.example.Gmex.Repository.EthLogRepository;
import com.example.Gmex.Repository.EthTransactionRepository;
import com.example.Gmex.Service.EthereumSyncService;
import com.example.Gmex.Utils.EthJsonRpcClient;
import com.example.Gmex.dto.Response.EthBlockRpcResult;
import com.example.Gmex.dto.Response.EthTxLogRpc;
import com.example.Gmex.dto.Response.EthTxReceiptRpcResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EthereumSyncServiceImpl implements EthereumSyncService {

    private final EthJsonRpcClient rpcClient;
    private final EthSyncProperties syncProperties;
    private final EthBlockRepository blockRepository;
    private final EthTransactionRepository txRepository;
    private final EthLogRepository logRepository;

    @Override
    @Transactional
    public void syncLatestBlocks() {
        if (!syncProperties.isEnabled()) {
            return;
        }

        String latestHex = rpcClient.getLatestBlockNumberHex();
        long latest = hexToLong(latestHex);

        long from = Math.max(0, latest - (syncProperties.getBlocksToKeep() - 1L));
        long to = latest;

        for (long bn = from; bn <= to; bn++) {
            syncOneBlockInNewTx(bn);
        }

        Long maxStored = blockRepository.findMaxStoredBlockNumber();
        if (maxStored != null) {
            long minToKeep = Math.max(0, maxStored - (syncProperties.getBlocksToKeep() - 1L));
            blockRepository.deleteBlocksOlderThan(minToKeep);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void syncOneBlockInNewTx(long blockNumber) {
        upsertBlockTxAndLogs(blockNumber);

        // optional but useful: force SQL execution now
        blockRepository.flush();
        logRepository.flush();
    }

    @Override
    public EthBlock getBlockByNumber(Long blockNumber) {
        return blockRepository.findByBlockNumber(blockNumber)
                .orElseThrow(() -> new RuntimeException("Block not found: " + blockNumber));
    }

    @Override
    public List<EthBlock> getLatestBlocks(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, syncProperties.getBlocksToKeep()));
        return blockRepository.findLatest(PageRequest.of(0, safeLimit));
    }

    @Override
    public EthTransaction getTransactionByHash(String txHash) {
        return txRepository.findByTxHash(txHash)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + txHash));
    }

    @Override
    public List<EthLog> getLogsByAddress(String address) {
        return logRepository.findByAddressIgnoreCase(address);
    }

    private void upsertBlockTxAndLogs(long blockNumber) {
        String blockHex = toHex(blockNumber);

        // false => only tx hashes list (fast + minimal)
        EthBlockRpcResult rpcBlock = rpcClient.getBlockByNumberHex(blockHex, false);
        if (rpcBlock == null || rpcBlock.getHash() == null || rpcBlock.getNumber() == null) {
            return;
        }

        long bn = hexToLong(rpcBlock.getNumber());
        Instant ts = Instant.ofEpochSecond(hexToLong(rpcBlock.getTimestamp()));

        EthBlock block = blockRepository.findByBlockNumber(bn).orElseGet(EthBlock::new);

        block.setBlockNumber(bn);
        block.setBlockHash(rpcBlock.getHash());
        block.setParentHash(rpcBlock.getParentHash());
        block.setTimestamp(ts);

        // replace tx hashes for this block (idempotent + handles reorg)
        block.getTransactions().clear();

        List<String> hashes = rpcBlock.getTransactions() == null ? List.of() : rpcBlock.getTransactions();
        List<EthTransaction> txs = new ArrayList<>(hashes.size());

        for (String hash : hashes) {
            EthTransaction tx = EthTransaction.builder()
                    .txHash(hash)
                    .blockNumber(bn)
                    .block(block)
                    .build();
            txs.add(tx);
        }

        block.getTransactions().addAll(txs);

        // saving block cascades tx save due to cascade = ALL
        blockRepository.save(block);

        // ---- NEW: receipts -> logs ----
        syncLogsForTxHashes(bn, hashes);
    }

    private void syncLogsForTxHashes(long blockNumber, List<String> txHashes) {
        if (txHashes == null || txHashes.isEmpty()) return;

        // 1) Fetch receipts and build log rows
        List<EthLog> allLogs = new ArrayList<>();

        for (String txHash : txHashes) {
            EthTxReceiptRpcResult receipt = rpcClient.getTransactionReceipt(txHash);
            if (receipt == null || receipt.getLogs() == null || receipt.getLogs().isEmpty()) {
                continue;
            }

            Long bn = receipt.getBlockNumber() == null ? blockNumber : hexToLong(receipt.getBlockNumber());

            for (EthTxLogRpc l : receipt.getLogs()) {
                Integer logIndex = l.getLogIndex() == null ? null : (int) hexToLong(l.getLogIndex());
                String topicsJson = (l.getTopics() == null) ? "[]" : toTopicsJson(l.getTopics());

                EthLog row = EthLog.builder()
                        .txHash(txHash)
                        .blockNumber(bn)
                        .logIndex(logIndex)
                        .address(l.getAddress())
                        .topicsJson(topicsJson)
                        .data(l.getData())
                        .removed(l.getRemoved())
                        .build();

                allLogs.add(row);
            }
        }

        if (allLogs.isEmpty()) return;

        // 2) Idempotent write: delete existing logs for these tx hashes, then insert fresh
        Set<String> uniqTx = allLogs.stream().map(EthLog::getTxHash).collect(Collectors.toSet());
        logRepository.deleteByTxHashIn(uniqTx);

        // 3) Insert new logs
        logRepository.saveAll(allLogs);
    }

    private static String toTopicsJson(List<String> topics) {
        if (topics == null || topics.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < topics.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(topics.get(i)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private static long hexToLong(String hex) {
        if (hex == null) return 0;
        String clean = hex.startsWith("0x") ? hex.substring(2) : hex;
        if (clean.isEmpty()) return 0;
        return Long.parseUnsignedLong(clean, 16);
    }

    private static String toHex(long n) {
        return "0x" + Long.toHexString(n);
    }
}
