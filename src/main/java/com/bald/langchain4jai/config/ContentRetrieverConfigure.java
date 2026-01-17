package com.bald.langchain4jai.config;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 标准RAG
 * @author Bald
 * @date 2026/1/15 17:05
 */
@Configuration
public class ContentRetrieverConfigure {

    @Resource
    private QwenEmbeddingModel qwenEmbeddingModel;

    @Resource
    private EmbeddingStore<TextSegment> qwenEmbeddingStore;

    @Bean
    public ContentRetriever contentRetriever(){
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("src/main/resources/doc");
        DocumentByParagraphSplitter documentByParagraphSplitter = new DocumentByParagraphSplitter(200, 20);

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                // splitting each Document into TextSegments of 1000 tokens each, with a 200-token overlap
                .documentSplitter(documentByParagraphSplitter)
                // adding a name of the Document to each TextSegment to improve the quality of search
                .textSegmentTransformer(textSegment -> TextSegment.from(
                        textSegment.metadata().getString("file_name") + "\n" + textSegment.text(),
                        textSegment.metadata()
                ))
                .embeddingModel(qwenEmbeddingModel)
                .embeddingStore(qwenEmbeddingStore)
                .build();

        ingestor.ingest(documents);

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(qwenEmbeddingStore)
                .embeddingModel(qwenEmbeddingModel)
                .maxResults(5)
                .minScore(0.6)
                .build();
    }

}
