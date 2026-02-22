package com.example.Gmex.dto.Response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EthTxLogRpc {
    private String address;
    private List<String> topics;
    private String data;
    private String logIndex;   // hex
    private Boolean removed;
}
