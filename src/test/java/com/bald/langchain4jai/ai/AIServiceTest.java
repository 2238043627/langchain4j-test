package com.bald.langchain4jai.ai;

import com.bald.langchain4jai.entity.Person;
import com.bald.langchain4jai.service.AIChatService;
import com.bald.langchain4jai.service.ChatService;
import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.request.ResponseFormatType;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchema;
import dev.langchain4j.model.chat.request.json.JsonSchemaElement;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.TokenUsage;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.ToolExecution;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author Bald
 * @date 2026/1/13 20:45
 */
@SpringBootTest
@Slf4j
public class AIServiceTest {

    @Resource
    private ChatModel zhipuChatModel;

    @Resource
    private AIChatService aiChatService;


    @Test
    public void aiServiceChatByCreate(){
        AIChatService aiChatService = AiServices.create(AIChatService.class, zhipuChatModel);
        String response = aiChatService.chat("您好，介绍一下自己");
        System.out.println(response);
    }

    @Test
    public void aiServiceChatByInjection(){
        String response = aiChatService.chat("您好，介绍一下自己");
        System.out.println("response: " + response);
    }

    @Test
    public void aiServiceChatStstemPrompt(){
        String response = aiChatService.travelChat("帮我规划以下三天的武汉旅游规划");
        System.out.println("response: " + response);
    }

    // 记忆功能
    @Test
    public void aiServiceChatMemory(){
        String response1 = aiChatService.memoryChat(1, "你好，我是kangkang，我喜欢甜品,很高兴认识你。");
        String response2 = aiChatService.memoryChat(2, "你好，我是mingming，我喜欢吃辣的,很高兴认识你。");
        System.out.println("response1: " + response1);
        System.out.println("response2: " + response2);

        response1 = aiChatService.memoryChat(1, "kangkang喜欢吃什么?");
        response2 = aiChatService.memoryChat(1, "mingming喜欢吃什么?");
        System.out.println("response1: " + response1);
        System.out.println("response2: " + response2);

        response1 = aiChatService.memoryChat(2, "kangkang喜欢吃什么?");
        response2 = aiChatService.memoryChat(2, "mingming喜欢吃什么?");
        System.out.println("response1: " + response1);
        System.out.println("response2: " + response2);
    }

    // 所有输出
    @Test
    public void aiServiceChatOutlineResult(){
        Result<List<String>> result = aiChatService.generateOutlineFor("为我生成一份Java后端开发的学习路线");

        List<String> outline = result.content();
        TokenUsage tokenUsage = result.tokenUsage();
        List<Content> sources = result.sources();
        List<ToolExecution> toolExecutions = result.toolExecutions();
        FinishReason finishReason = result.finishReason();
        ChatResponse finalResponse = result.finalResponse();

        System.out.println("outline: " + outline);
        System.out.println("tokenUsage: " + tokenUsage);
        System.out.println("sources: " + sources);
        System.out.println("toolExecutions: " + toolExecutions);
        System.out.println("finishReason: " + finishReason);
        System.out.println("finalResponse: " + finalResponse);
    }

    // POJO 结构化输出
    @Test
    public void aiServiceChatPojoStructuredOutputs(){
        Person person = aiChatService.extractPersonFrom("你好，我是bald，我今年25岁，目前在中国地质大学（武汉）研三在读，专业是计算机技术");
        System.out.println("提取出人的信息: " + person.toString());
    }

    // JSON 结构化输出
    @Test
    public void aiServiceChatJsonStructuredOutputs(){
        UserMessage userMessage = UserMessage.from("你好，我是bald，我今年25岁，目前在中国地质大学（武汉）研三在读");
        ResponseFormat responseFormat = ResponseFormat.builder()
                .type(ResponseFormatType.JSON)
                .jsonSchema(JsonSchema.builder()
                        .name("Person")
                        .rootElement(JsonObjectSchema.builder()
                                .addStringProperty("name")
                                .addIntegerProperty("age")
                                .addStringProperty("occupation")
                                .build())
                        .build())
                .build();

        ChatRequest chatRequest = ChatRequest.builder()
                .messages(userMessage)
                .responseFormat(responseFormat)
                .build();

        String result = aiChatService.jsonStructurOutput(chatRequest);
        System.out.println("提取出人的信息: " + result);
    }

    // 流式输出
    @Test
    public void streamChat(){

        aiChatService.streamChat("为我生成一份Java后端开发的学习路线")
                .doOnNext(chunk -> log.info("chunk: {}", chunk))
                .map(chunk -> ServerSentEvent.<String>builder()
                                .data(String.valueOf(chunk))
                                .build());
    }

    // 简单rag
    @Test
    void easyRag(){
//        Result<List<String>> result = aiChatService.easyRag(1, "常见的java基础面试题有哪些?");
//        List<String> content = result.content();
//        List<Content> sources = result.sources();
//        ChatResponse chatResponse = result.finalResponse();
//
//        System.out.println("content :" + content);
////        System.out.println("sources :" + sources);
//        System.out.println("ai response :" + chatResponse);

        String response = aiChatService.easyRag(1, "常见的java基础面试题有哪些?给出五条问题即可,不用生成答案");
        System.out.println("ai response: " + response);
    }

    // 标准rag
    @Test
    void naiveRag(){
        String response = aiChatService.naiveRag(1, "我是bald,请为我生成常见的java基础面试题有哪些?给出五条即可");
        System.out.println("ai response1: " + response);

        response = aiChatService.naiveRag(1, "我叫什么?");
        System.out.println("ai response1: " + response);
    }

    // tool 调用
    @Test
    void toolTest(){
        String response = aiChatService.toolChat(1, "最新的RAG技术有哪几种?总结一下");
        System.out.println("ai response: " + response);
    }

    // mcp 调用
    @Test
    void mcpTest(){
        String response = aiChatService.mcpChat(1, "武汉今天的天气怎么样?");
        System.out.println("ai response: " + response);
    }


}
