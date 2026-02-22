package com.example.Gmex.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JsonRpcResponse<T> {
    private String jsonrpc;
    private Long id;
    private T result;
    private JsonRpcError error;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @lombok.ToString
    public static class JsonRpcError {
        private Integer code;
        private String message;
        private Object data;
    }
}
