package com.bald.langchain4jai;

import com.bald.langchain4jai.tool.SerpApiSearchTool;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

/**
 * @author Bald
 * @date 2026/1/15 21:10
 */
@SpringBootTest
public class SearchToolTest {

    @Test
    public void searchToolTest() throws IOException {
        SerpApiSearchTool searchTool = new SerpApiSearchTool();
        String result = searchTool.search("武汉出名的景点有哪些?");

        System.out.println(result);
    }
}
