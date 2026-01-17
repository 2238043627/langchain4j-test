package com.bald.langchain4jai.factory;

import com.bald.langchain4jai.service.AIChatService;
import com.bald.langchain4jai.tool.SerpApiSearchTool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author Bald
 * @date 2026/1/14 17:24
 */
@Configuration
@Slf4j
public class AIChatServiceFactory {

    @Resource
    private ChatModel zhipuChatModel;

    @Resource
    private StreamingChatModel zhipuStreamingChatModel;

    // 标准RAG
    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private McpToolProvider mcpToolProvider;

//    @Resource
//    private OpenAiStreamingChatModel openAiStreamingChatModel;

    @Bean
    public AIChatService aiChatServiceFactory(){
//        ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .maxMessages(10)
//                .build();
//
//        log.info("chatMemory: {}", chatMemory);
          // 普通RAG
//        List<Document> documents = FileSystemDocumentLoader.loadDocuments("src/main/resources/doc");
//        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore();
//        EmbeddingStoreIngestor.ingest(documents, embeddingStore);

        RetrievalAugmentor retrievalAugmentor = DefaultRetrievalAugmentor.builder()
                .queryRouter(query -> List.of(contentRetriever))
                .contentInjector(DefaultContentInjector.builder()
                        // 自定义拼接知识库到UserMessgae的模板
                        .promptTemplate(PromptTemplate.from("{{userMessage}}\n回答可以参考下面的知识库内容:\n{{contents}}"))
                        .build())
                .build();

        return AiServices.builder(AIChatService.class)
                .chatModel(zhipuChatModel)
                .streamingChatModel(zhipuStreamingChatModel)
                // 每个用户都有独立的chatMemory
                .chatMemoryProvider(memoryId  -> MessageWindowChatMemory.withMaxMessages(10))
                // 标准RAG
//                .contentRetriever(contentRetriever)
                // 高级RAG
                .retrievalAugmentor(retrievalAugmentor)
                // 从知识库中查询到的内容不增强到chatMemorory中
                .storeRetrievedContentInChatMemory(false)
                .tools(new SerpApiSearchTool())
                .toolProvider(mcpToolProvider)
                // 简单RAG
//                .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
                .build();
    }

//    @Resource
//    private ChatModel qwenChatModel;
//
//    @Resource
//    private StreamingChatModel qwenStreamingChatModel;
//
//    @Bean
//    public AIChatService aiChatServiceFactory() {
//        // 会话记忆
//        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);
//        // 构造 AI Service
//        AIChatService aiChatService = AiServices.builder(AIChatService.class)
//                .chatModel(qwenChatModel)
//                .streamingChatModel(qwenStreamingChatModel)
//                .chatMemory(chatMemory)
//                .chatMemoryProvider(memoryId ->
//                        MessageWindowChatMemory.withMaxMessages(10)) // 每个会话独立存储
//                .build();
//        return aiChatService;
//    }

}
