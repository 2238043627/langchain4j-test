package com.bald.langchain4jai.service;

import com.bald.langchain4jai.entity.Person;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

import java.util.List;

//@AiService(chatModel="zhipuChatModel")
public interface AIChatService {


    String chat(String userMessage);

    // memory chat
    String memoryChat(@MemoryId int memoryId, @UserMessage String message);

    @SystemMessage(fromResource = "travel-prompt.txt")
    String travelChat(String message);

    Result<List<String>> generateOutlineFor(String topic);

    // POJO 结构化输出
    Person extractPersonFrom(String message);

    // JSON 结构化输出
    @SystemMessage("严格按照给定的格式输出,不需要给出额外的解释说明;如果信息不明确，使用 null")
    String jsonStructurOutput(ChatRequest chatRequest);

    // 流式输出
    Flux<String> streamChat(String message);

    // 简单rag
//    Result<List<String>> easyRag(@MemoryId int memoryId, @UserMessage String message);
    String easyRag(@MemoryId int memoryId, @UserMessage String message);

    // 标准rag
    String naiveRag(@MemoryId int memoryId, @UserMessage String message);

    // 工具调用
    String toolChat(@MemoryId int memoryId, @UserMessage String message);

    // MCP
    String mcpChat(@MemoryId int memoryId, @UserMessage String message);
}
