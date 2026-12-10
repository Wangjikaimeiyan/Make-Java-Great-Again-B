package com.example.Config;

import com.example.tools.AccountVerification;
import com.example.tools.DishTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

//    deepseekChat
    @Bean
    public ChatClient deepseekClient(Advisor advisor, ChatClient.Builder chatClientBuilder,
                                 DishTools dishTools/* 菜品工具 */, AccountVerification accountVerification
                                 ) {
        return chatClientBuilder
                .defaultAdvisors(advisor)
                .defaultTools(dishTools,accountVerification) // 添加菜品工具
                .build();
    }

    /**
     * 配置ChatClient的顾问，用于日志记录
     */
    @Bean
    public Advisor advisor() { // ChatClient builder
        return new SimpleLoggerAdvisor();
    }

//    继续创建一个embedding的模型，用于操作向量库
//    @Bean
//    public ChatClient embeddingClient() {
//        return new ChatClient.Builder()
//                .baseUrl("http://localhost:8080")
//                .build();
//    }
}
