package com.example.Gmex.Configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "eth.sync")
public class EthSyncProperties {
    private boolean enabled = true;
    private long intervalMs = 15000;
    private int blocksToKeep = 50;
}
