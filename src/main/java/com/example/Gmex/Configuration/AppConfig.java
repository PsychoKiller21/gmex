package com.example.Gmex.Configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({EthSyncProperties.class, EthRpcProperties.class})
public class AppConfig {
}
