package com.bald.langchain4jai.tool;

import dev.langchain4j.agent.tool.Tool;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @author Bald
 * @date 2026/1/15 21:05
 */
@Slf4j
public class SerpApiSearchTool {

    private static final String SERPAPI_API_KEY = "****";
    private static final String SERPAPI_URL = "https://serpapi.com/search";

    /**
     * 根据关键词执行 Google 搜索，返回 JSON 字符串结果
     *
     * @param keyword 搜索关键词
     * @return JSON 格式的搜索结果（字符串）
     * @throws IOException 网络或IO异常
     */
    @Tool(name = "serpApiWebSearch", value = "这是一个网页搜索引擎。当你需要回答关于时事、事实以及在你的知识库中找不到的信息时，应使用此工具根据关键词keyword进行搜索。")
    public String search(String keyword) throws IOException {
        log.info("============开始搜索============");
        log.info("要搜索的关键词为: {}", keyword);
        // 构建请求 URL
        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8.toString());
        String urlStr = SERPAPI_URL + "?engine=google&q=" + encodedKeyword + "&api_key=" + SERPAPI_API_KEY;

        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("HTTP request failed with response code: " + responseCode);
        }

        // 读取响应内容
        try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line).append("\n");
            }
            return response.toString();
        } finally {
            connection.disconnect();
        }
    }
}
