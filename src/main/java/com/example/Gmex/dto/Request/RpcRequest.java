package com.example.Gmex.dto.Request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RpcRequest {
    private String jsonrpc;
    private Integer id;
    private String method;
    private List<Object> params;
}
