//package com.bald.langchain4jai.service.impl;
//
//import dev.langchain4j.data.message.AiMessage;
//import dev.langchain4j.data.message.UserMessage;
//import dev.langchain4j.model.chat.response.ChatResponse;
//import dev.langchain4j.model.chat.response.PartialThinking;
//import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
//import dev.langchain4j.model.openai.OpenAiChatModel;
//import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
///**
// * @author Bald
// * @date 2026/1/14 16:03
// */
//@Service
//@Slf4j
//public class OpenAIChatService {
//
//    // 最开始引用的 langchain4j-open-ai-spring-boot-starter
//    @Resource
//    private OpenAiChatModel openAiChatModel;
//
//    @Resource
//    private OpenAiStreamingChatModel openAiStreamingChatModel;
//
////    public OpenAIChatService(OpenAiChatModel openAiChatModel, OpenAiStreamingChatModel openAiStreamingChatModel){
////        this.openAiChatModel = openAiChatModel;
////        this.openAiStreamingChatModel = openAiStreamingChatModel;
////    }
//
//    public String openaiChat(String message) {
//        UserMessage userMessage = UserMessage.from(message);
//        ChatResponse chatResponse = openAiChatModel.chat(userMessage);
//        AiMessage aiMessage = chatResponse.aiMessage();
//        log.info("aiMessage: {}", aiMessage);
//        return aiMessage.text();
//    }
//
//    public void openaiStreamChat(String message) {
//        openAiStreamingChatModel.chat(message, new StreamingChatResponseHandler() {
//            @Override
//            public void onPartialResponse(String partialResponse) {
//                System.out.println("onPartialResponse: " + partialResponse);
//            }
//
//            @Override
//            public void onPartialThinking(PartialThinking partialThinking) {
//                System.out.println("onPartialThinking: " + partialThinking);
//            }
//
//            @Override
//            public void onCompleteResponse(ChatResponse completeResponse) {
//                System.out.println("onCompleteResponse: " + completeResponse);
//            }
//
//            @Override
//            public void onError(Throwable error) {
//                error.printStackTrace();
//            }
//        });
//
//        // 更紧凑
////        zhipuStreamingChatModel.chat(message, onPartialResponse(System.out::print));
//    }
//}
