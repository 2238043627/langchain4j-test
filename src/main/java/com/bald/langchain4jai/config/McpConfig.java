package com.bald.langchain4jai.config;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Bald
 * @date 2026/1/15 22:15
 */
@Configuration
public class McpConfig {

    @Value("${map.sse-key}")
    private String sseKey;

    @Value("${map.sse-url}")
    private String sseUrl;

    @Bean
    public McpToolProvider mcpToolProvider(){

        // HttpMcpTransport api 从1.4.0-beta7开始被弃用，引用的版本要低于 1.4.0-beta7，最好是 1.1.0-beta7
        McpTransport transport = new HttpMcpTransport.Builder()
                .sseUrl(sseUrl)
                .logRequests(true) // 开启日志，查看更多信息
                .logResponses(true)
                .build();

        McpClient mcpClient = new DefaultMcpClient.Builder()
                .key(sseKey)
                .transport(transport)
                .build();

        McpToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();

        return toolProvider;
    }
}
