package com.example.Gmex.dto.Request;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockResponse {
    private Long blockNumber;
    private String blockHash;
    private String parentHash;
    private Instant timestamp;
    private List<String> transactionHashes;
}
