package com.example.Gmex.dto.Request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RpcResponse<T> {
    private String jsonrpc;
    private Integer id;
    private T result;
    private Object error;
}
