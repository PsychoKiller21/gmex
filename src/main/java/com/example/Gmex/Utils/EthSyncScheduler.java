package com.example.Gmex.Utils;

import com.example.Gmex.Configuration.EthSyncProperties;
import com.example.Gmex.Service.EthereumSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EthSyncScheduler {
    private final EthereumSyncService ethereumSyncService;
    private final EthSyncProperties props;

    @Scheduled(fixedDelayString = "${eth.sync.interval-ms:15000}")
    public void runSync() {
        if (!props.isEnabled()) {
            return;
        }
        try {
            ethereumSyncService.syncLatestBlocks();
            log.info("ETH sync completed successfully");
        } catch (Exception e) {
            log.error("ETH sync failed", e);
        }
    }
}
