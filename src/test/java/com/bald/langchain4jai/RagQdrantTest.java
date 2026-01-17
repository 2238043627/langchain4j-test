package com.bald.langchain4jai;

import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.qdrant.QdrantContainer;

import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * @author Bald
 * @date 2026/1/16 20:19
 */
@SpringBootTest
public class RagQdrantTest {

    @Resource
    private QwenEmbeddingModel qwenEmbeddingModel;

    // qdrant cloud url
    private String qdrantHost = "****";
    private String qdrantApiKey = "****";
    private int grpcPort = 6334;
    private String collectionName = "***";
    private Collections.Distance distance = Collections.Distance.Cosine;
    private int dimension = 384;

    @Test
    public void qdrantTest() {
        try {
            // 构建 EmbeddingStore
            EmbeddingStore<TextSegment> embeddingStore =
                    QdrantEmbeddingStore.builder()
                            .host(qdrantHost)          // ← 纯 host
                            .port(grpcPort)
                            .collectionName(collectionName)
                            .apiKey(qdrantApiKey)
                            .payloadTextKey("content")
                            .useTls(true)              // ← 显式启用 TLS（关键！）
                            .build();

            // 手动创建 client
            QdrantClient client = new QdrantClient(
                    QdrantGrpcClient.newBuilder(qdrantHost, grpcPort, true) // ← useTls = true
                            .withApiKey(qdrantApiKey)
                            .build()
            );

            // 创建集合（如果不存在）
            if (!client.collectionExistsAsync(collectionName).get()) {
                client.createCollectionAsync(
                        collectionName,
                        Collections.VectorParams.newBuilder()
                                .setDistance(distance)
                                .setSize(dimension)
                                .build()
                ).get();
            }

            // 添加文档
            TextSegment segment1 = TextSegment.from("I've been to France twice.");
            Embedding embedding1 = qwenEmbeddingModel.embed(segment1).content();
            embeddingStore.add(embedding1, segment1);

            TextSegment segment2 = TextSegment.from("New Delhi is the capital of India.");
            Embedding embedding2 = qwenEmbeddingModel.embed(segment2).content();
            embeddingStore.add(embedding2, segment2);

            TextSegment segment3 = TextSegment.from("机器学习是人工智能的一个分支，通过算法让计算机从数据中学习模式。主要包括监督学习、无监督学习和强化学习三种类型");
            Embedding embedding3 = qwenEmbeddingModel.embed(segment3).content();
            embeddingStore.add(embedding3, segment3);

            TextSegment segment4 = TextSegment.from("python是一种解释型的高级语言,现在非常的流行,常用于机器学习,深度学习,数据处理等");
            Embedding embedding4 = qwenEmbeddingModel.embed(segment4).content();
            embeddingStore.add(embedding4, segment4);

            // 查询 1
            queryAndPrint(embeddingStore, "Did you ever travel abroad?");

            // 查询 2
            queryAndPrint(embeddingStore, "机器学习");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void queryAndPrint(EmbeddingStore<TextSegment> store, String query) throws Exception {
        System.out.println("=========开始查询[" + query + "]=========");
        Embedding queryEmbedding = qwenEmbeddingModel.embed(query).content();

        List<EmbeddingMatch<TextSegment>> matches = store.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(1)
                        .minScore(0.4)
                        .build()
        ).matches();

        if (!matches.isEmpty()) {
            for (EmbeddingMatch<TextSegment> match : matches) {
                System.out.println("匹配分数: " + match.score());
                System.out.println("查询到的内容为: " + match.embedded().text());
            }
        } else {
            System.out.println("未找到匹配结果（分数低于 0.4）");
        }
        System.out.println("=========[" + query + "]查询结束=========");
    }
}
