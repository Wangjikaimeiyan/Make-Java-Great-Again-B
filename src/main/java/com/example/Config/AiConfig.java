package com.example.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, Advisor advisor, ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder
                .defaultAdvisors(advisor)
                .build();
    }

    /**
     * 配置ChatClient的顾问，用于日志记录
     */
    @Bean
    public Advisor advisor() { // ChatClient builder
        return new SimpleLoggerAdvisor();
    }
}
