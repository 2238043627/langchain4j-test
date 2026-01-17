package com.bald.langchain4jai.service.impl;

import com.bald.langchain4jai.service.ChatService;
//import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
//import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.PartialThinking;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static dev.langchain4j.model.LambdaStreamingResponseHandler.onPartialResponse;

/**
 * @author Bald
 * @date 2026/1/13 17:21
 */
@Service
@Slf4j
public class ChatServiceImpl implements ChatService {

//    @Value("${ai.api-key}")
//    private String API_KEY;
//
//    @Value("${ai.url}")
//    private String BASE_URL;
//
//    @Value("${ai.model}")
//    private String MODEL;

    @Resource
    private StreamingChatModel zhipuStreamingChatModel;

    @Resource
    private ChatModel zhipuChatmodel;

    private static final String SYSTEM_MESSAGE = """
       你是旅游推荐大师，帮助用户规划旅行计划。根据用户的提问关注但是不包括以下3个方向：
       1. 美食
       2. 旅游景点
       3. 酒店
       给出清晰详细的旅游规划
       """;

//    public ChatServiceImpl(OpenAiStreamingChatModel streamModel, OpenAiChatModel model){
////        this.streamModel = streamModel;
//        this.openaiChatModel = model;
////        this.streamModel = OpenAiStreamingChatModel.builder()
////                .apiKey(API_KEY)
////                .baseUrl(BASE_URL)
////                .modelName(MODEL)
////                .build();
//    }

//    public ChatServiceImpl(){
//        this.streamModel = ZhipuAiStreamingChatModel.builder()
//                .apiKey(API_KEY)
//                .baseUrl(BASE_URL)
//                .model(MODEL)
//                .logRequests(true)
//                .logResponses(true)
//                .build();
//        this.model = ZhipuAiChatModel.builder()
//                .apiKey(API_KEY)
//                .baseUrl(BASE_URL)
//                .model(MODEL)
//                .logRequests(true)
//                .logResponses(true)
//                .build();
//    }

    @Override
    public void streamChat(String message) {
        zhipuStreamingChatModel.chat(message, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String partialResponse) {
                System.out.println("onPartialResponse: " + partialResponse);
            }

            @Override
            public void onPartialThinking(PartialThinking partialThinking) {
                System.out.println("onPartialThinking: " + partialThinking);
            }

            @Override
            public void onCompleteResponse(ChatResponse completeResponse) {
                System.out.println("onCompleteResponse: " + completeResponse);
            }

            @Override
            public void onError(Throwable error) {
                error.printStackTrace();
            }
        });

        // 更紧凑
//        zhipuStreamingChatModel.chat(message, onPartialResponse(System.out::print));
    }

    @Override
    public String chat(String message) {
        UserMessage userMessage = UserMessage.from(message);
        ChatResponse chatResponse = zhipuChatmodel.chat(userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("aiMessage: {}", aiMessage);
        return aiMessage.text();
    }

    @Override
    public void chatWithSystemPrompt(String message) {
        UserMessage userMessage = UserMessage.from(message);
        SystemMessage systemMessage = SystemMessage.from(SYSTEM_MESSAGE);
        ChatRequest chatRequest = ChatRequest.builder()
                .messages(List.of(userMessage, systemMessage))
                .build();
        zhipuStreamingChatModel.chat(chatRequest, onPartialResponse(System.out::print));
    }
}
