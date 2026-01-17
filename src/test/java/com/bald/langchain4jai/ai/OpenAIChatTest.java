//package com.bald.langchain4jai.ai;
//
//import com.bald.langchain4jai.service.impl.OpenAIChatService;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
///**
// * @author Bald
// * @date 2026/1/13 20:45
// */
//@SpringBootTest
//@Slf4j
//public class OpenAIChatTest {
//
//    @Autowired
//    private OpenAIChatService openAIChatService;
//
//    @Test
//    public void openaiChat(){
//        String message = "介绍一下你自己";
//        String aiMessage = openAIChatService.openaiChat(message);
//        log.info("非流式输出： {}", aiMessage);
//    }
//
//    @Test
//    public void openaiStreamingChat(){
//        String message = "介绍一下你自己";
//        openAIChatService.openaiStreamChat(message);
//    }
//
//}
