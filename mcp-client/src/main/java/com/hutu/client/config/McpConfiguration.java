package com.hutu.client.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfiguration {

    @Bean
    public ChatClient chatClient(OllamaChatModel model, ToolCallbackProvider toolCallbackProvider) {

        return ChatClient
                .builder(model)
//                .defaultSystem(SYS_RAG_PROMPT)
                // 光配置mcp还没有用，还要让ai来使用
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }
}