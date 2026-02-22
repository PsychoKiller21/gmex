package com.example.Gmex.Controllers;

import com.example.Gmex.Entity.EthBlock;
import com.example.Gmex.Entity.EthLog;
import com.example.Gmex.Entity.EthTransaction;
import com.example.Gmex.Service.EthereumSyncService;
import com.example.Gmex.dto.Request.BlockResponse;
import com.example.Gmex.dto.Response.TxResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EthController {

    private final EthereumSyncService ethereumSyncService;

    @GetMapping("/blocks/{blockNumber}")
    public BlockResponse getBlock(@PathVariable Long blockNumber) {
        EthBlock b = ethereumSyncService.getBlockByNumber(blockNumber);
        List<String> txHashes = b.getTransactions().stream().map(EthTransaction::getTxHash).toList();

        return BlockResponse.builder()
                .blockNumber(b.getBlockNumber())
                .blockHash(b.getBlockHash())
                .parentHash(b.getParentHash())
                .timestamp(b.getTimestamp())
                .transactionHashes(txHashes)
                .build();
    }

    @GetMapping("/blocks/latest")
    public List<BlockResponse> latestBlocks(@RequestParam(defaultValue = "10") int limit) {
        return ethereumSyncService.getLatestBlocks(limit).stream().map(b -> BlockResponse.builder()
                .blockNumber(b.getBlockNumber())
                .blockHash(b.getBlockHash())
                .parentHash(b.getParentHash())
                .timestamp(b.getTimestamp())
                .transactionHashes(b.getTransactions().stream().map(EthTransaction::getTxHash).toList())
                .build()
        ).toList();
    }

    @GetMapping("/transactions/{hash}")
    public TxResponse getTx(@PathVariable("hash") String hash) {
        EthTransaction tx = ethereumSyncService.getTransactionByHash(hash);
        return TxResponse.builder()
                .txHash(tx.getTxHash())
                .blockNumber(tx.getBlockNumber())
                .build();
    }

    // Optional: manual trigger (useful for testing)
    @PostMapping("/sync")
    public String syncNow() {
        ethereumSyncService.syncLatestBlocks();
        return "Sync triggered";
    }

    @GetMapping("/events/{address}")
    public List<EthLog> getEventsByAddress(@PathVariable String address) {
        return ethereumSyncService.getLogsByAddress(address);
    }
}
