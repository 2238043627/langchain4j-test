package com.bald.langchain4jai.config;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Bald
 * @date 2026/1/15 16:56
 */
@Configuration
@ConfigurationProperties(prefix = "ai.dashscope-embedding")
@Data
public class QwenEmbeddingModelConfig {

    private String apiKey;

    private String modelName;

    @Bean
    public QwenEmbeddingModel qwenEmbeddingModel(){
        return QwenEmbeddingModel.builder()
                .modelName(modelName)
                .apiKey(apiKey)
                .build();
    }

}
