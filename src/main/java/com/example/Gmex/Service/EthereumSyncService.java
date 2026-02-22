package com.example.Gmex.Service;

import com.example.Gmex.Entity.EthBlock;
import com.example.Gmex.Entity.EthLog;
import com.example.Gmex.Entity.EthTransaction;

import java.util.List;

public interface EthereumSyncService {
    void syncLatestBlocks();

    EthBlock getBlockByNumber(Long blockNumber);

    List<EthBlock> getLatestBlocks(int limit);

    EthTransaction getTransactionByHash(String txHash);

    List<EthLog> getLogsByAddress(String address);
}
