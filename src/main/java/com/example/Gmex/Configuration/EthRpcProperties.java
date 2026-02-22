package com.example.Gmex.Configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "eth.rpc")
public class EthRpcProperties {
    private String url;
}
