package com.example.Gmex.dto.Response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TxResponse {
    private String txHash;
    private Long blockNumber;
}
