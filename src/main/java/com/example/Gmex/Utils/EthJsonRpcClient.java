package com.example.Gmex.Utils;

import com.example.Gmex.Configuration.EthRpcProperties;
import com.example.Gmex.dto.Request.JsonRpcRequest;
import com.example.Gmex.dto.Request.RpcRequest;
import com.example.Gmex.dto.Request.RpcResponse;
import com.example.Gmex.dto.Response.EthBlockRpcResult;
import com.example.Gmex.dto.Response.EthTxReceiptRpcResult;
import com.example.Gmex.dto.Response.JsonRpcResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class EthJsonRpcClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${eth.rpc.url}")
    private String rpcUrl;

    public String getLatestBlockNumberHex() {
        RpcResponse<String> resp = call("eth_blockNumber", List.of(), String.class);
        return resp == null ? null : resp.getResult();
    }

    public EthBlockRpcResult getBlockByNumberHex(String blockNumberHex, boolean fullTxObjects) {
        RpcResponse<EthBlockRpcResult> resp = call("eth_getBlockByNumber",
                List.of(blockNumberHex, fullTxObjects),
                EthBlockRpcResult.class
        );
        return resp == null ? null : resp.getResult();
    }

    public EthTxReceiptRpcResult getTransactionReceipt(String txHash) {
        RpcResponse<EthTxReceiptRpcResult> resp = call("eth_getTransactionReceipt", List.of(txHash), EthTxReceiptRpcResult.class);
        return resp == null ? null : resp.getResult();
    }

    private <T> RpcResponse<T> call(String method, List<Object> params, Class<T> resultClass) {
        try {
            RpcRequest req = RpcRequest.builder()
                    .jsonrpc("2.0")
                    .id(1)
                    .method(method)
                    .params(params)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String body = objectMapper.writeValueAsString(req);

            ResponseEntity<String> response = restTemplate.exchange(
                    rpcUrl,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return null;
            }

            // Parse as Map first, then convert "result" to T (keeps it resilient)
            Map<String, Object> raw = objectMapper.readValue(response.getBody(), Map.class);
            Object resultNode = raw.get("result");

            RpcResponse<T> out = new RpcResponse<>();
            out.setJsonrpc((String) raw.get("jsonrpc"));
            out.setId(raw.get("id") == null ? null : ((Number) raw.get("id")).intValue());
            out.setError(raw.get("error"));

            if (resultNode == null) {
                out.setResult(null);
                return out;
            }

            T result = objectMapper.convertValue(resultNode, resultClass);
            out.setResult(result);
            return out;

        } catch (Exception e) {
            return null;
        }
    }
}
