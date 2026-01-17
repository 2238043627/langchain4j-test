package com.bald.langchain4jai.ai;

import com.bald.langchain4jai.service.AIChatService;
import com.bald.langchain4jai.service.ChatService;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author Bald
 * @date 2026/1/13 20:45
 */
@SpringBootTest
@Slf4j
public class ZhiPuChatTest {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatModel zhipuChatModel;


    @Test
    public void chat(){
        String message = "介绍一下你自己";
        String aiMessage = chatService.chat(message);
        log.info("非流式输出： {}", aiMessage);
    }

    @Test
    public void streamChat(){
//        String message = "python实现一个二分查找算法";
        String message = "介绍一下你自己";
        chatService.streamChat(message);
    }

    @Test
    public void chatWithSystemPrompt(){
        String message = "给出一个三天的武汉旅游规划";
        log.info("开始旅游规划");
        chatService.chatWithSystemPrompt(message);
    }

    @Test
    public void aiServiceChatByCreate(){
        AIChatService aiChatService = AiServices.create(AIChatService.class, zhipuChatModel);
        String response = aiChatService.chat("您好，介绍一下自己");
        System.out.println(response);
    }

}
