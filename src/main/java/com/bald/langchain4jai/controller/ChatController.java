package com.bald.langchain4jai.controller;

import com.bald.langchain4jai.service.AIChatService;
import com.bald.langchain4jai.service.ChatService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * @author Bald
 * @date 2026/1/13 17:03
 */
@RestController
@RequestMapping("/ai/v1")
@Slf4j
public class ChatController {

//    ChatLanguageModel chatLanguageModel;

    @Resource
    private ChatService chatService;

//    @Resource
//    private OpenAIChatService openAIChatService;

    @Resource
    private AIChatService aiChatService;

//    @Resource
//    private StreamingChatModel zhipuStreamingChatModel;

//    public ChatController(ChatLanguageModel chatLanguageModel) {
//        this.chatLanguageModel = chatLanguageModel;
//    }

    @GetMapping("/test")
    public String test(){
        return "Hello World!";
    }

//    @GetMapping("/chat")
//    public String model(@RequestParam(value = "message", defaultValue = "Hello") String message) {
//        return chatLanguageModel.chat(message);
//    }

//    @GetMapping("/openaiChat")
//    public String model(@RequestParam(value = "message", defaultValue = "Hello") String message) {
//        openAIChatService.openaiChat(message);
//        openAIChatService.openaiStreamChat(message);
//        return "Hello OpenaiService!";
//    }

    @GetMapping("/stream")
    public void streamChat(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        chatService.streamChat(message);
    }

    // 引入的智谱的依赖SSE返回给前端有问题，使用OpenAiStreamingChatModel之后可以解决，千问的依赖流式输出也没问题
    @GetMapping("/aiServiceStream")
    public Flux<ServerSentEvent<String>> aiServiceStream(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return aiChatService.streamChat(message)
                .doOnNext(chunk -> log.info("chunk: {}", chunk))
                .filter(content -> content != null)
                .filter(Objects::nonNull) // 👈 关键：过滤 null
                .filter(chunk -> !chunk.isBlank())
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(String.valueOf(chunk))
                        .build());
//                .concatWith(Flux.just(ServerSentEvent.<String>builder()
//                        .event("done")
//                        .data("[DONE]")
//                        .build()))
//                .onErrorResume(throwable -> Flux.just(ServerSentEvent.<String>builder()
//                        .event("error")
//                        .data("发生错误: " + throwable.getMessage())
//                        .build()));
    }

}
