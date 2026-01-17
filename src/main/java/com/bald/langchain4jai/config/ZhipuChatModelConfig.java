package com.bald.langchain4jai.config;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Bald
 * @date 2026/1/14 11:28
 */
@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class ZhipuChatModelConfig {

    private String apiKey;

    private String model;

    // 对于智谱大模型来说不用设置baseUrl，引入的依赖代码中默认有
    // 如果你自己设置了baseUrl，依赖中代码会拼接导致url错误
    @Bean
    public ChatModel zhipuChatModel(){
        return  ZhipuAiChatModel.builder()
                .apiKey(apiKey)
                .model(model)
                .maxToken(4096)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean
    public StreamingChatModel zhipuStreamingChatModel(){
        return ZhipuAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .model(model)
                .maxToken(4096)
                .logRequests(true)
                .logResponses(true)
                .build();
    }


    // 通义千问的ChatModel
//    @Resource
//    private ChatModelListener chatModelListener;
//    @Bean
//    public QwenChatModel qwenChatModel() {
//        return QwenChatModel.builder()
//                .apiKey(apiKey)
//                .modelName(model)
//                .listeners(List.of(chatModelListener))
//                .build();
//    }
//
//    @Bean
//    public QwenStreamingChatModel qwenStreamingChatModel(){
//        return QwenStreamingChatModel.builder()
//                .apiKey(apiKey)
//                .modelName(model)
//                .listeners(List.of(chatModelListener))
//                .build();
//    }
}
