package com.example.Gmex.dto.Response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EthBlockRpcResult {
    private String number;

    // hex string like "0x..."
    private String timestamp;

    @JsonProperty("hash")
    private String hash;

    @JsonProperty("parentHash")
    private String parentHash;

    // when eth_getBlockByNumber(..., false) => list of tx hashes
    private List<String> transactions;
}
