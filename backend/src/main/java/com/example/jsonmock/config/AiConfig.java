package com.example.jsonmock.config;

import com.example.jsonmock.controller.JsonAnalysisController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    @ConditionalOnProperty(
            name = "spring.ai.model.chat",
            havingValue = "openai"
    )
    ChatClient chatClient(ChatClient.Builder builder) {
        LOGGER.info("Init bean ChatClient");
        return builder.build();
    }
}
