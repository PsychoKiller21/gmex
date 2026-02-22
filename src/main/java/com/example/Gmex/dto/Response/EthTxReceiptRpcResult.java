package com.example.Gmex.dto.Response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EthTxReceiptRpcResult {
    private String transactionHash;
    private String blockNumber; // hex
    private List<EthTxLogRpc> logs;
}
