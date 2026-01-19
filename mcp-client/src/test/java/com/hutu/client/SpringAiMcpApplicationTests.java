package com.hutu.client;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.hutu.client.model.SearXngResult;
import com.hutu.client.splitter.MySplitter;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
class SpringAiMcpApplicationTests {

    @Resource
    private ChatClient chatClient;

    @Resource
    private VectorStore vectorStore;

    @Value("classpath:/data/test.txt")
    private org.springframework.core.io.Resource springAiResource;

    @Value("classpath:/data/test2.txt")
    private org.springframework.core.io.Resource iphoneResource;

    @Value("${searxng.base-url}")
    private String baseUrl;
    @Value("${searxng.counts}")
    private Integer counts;

    @Test
    void contextLoads() {
/*        Flux<String> content = chatClient.prompt("请给出一个java代码片段，要求实现一个方法，该方法接收一个字符串参数，返回该字符串的逆序结果。")
                .stream()
                .content();
        content.subscribe(System.out::println);*/

        System.out.println(chatClient.prompt("今天是周几，现在是几点")
                .call()
                .content());

    }

    /**
     * 测试向量数据库 自定义分割
     */
    @Test
    void testReg() {
        TextReader textReader = new TextReader(iphoneResource);
        List<Document> documents = textReader.get();
        System.out.println(JSONUtil.toJsonStr(documents));

        // 为了防止文档可能过大，这里可以进行裁剪
//        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();
        MySplitter mySplitter = new MySplitter();
        List<Document> splitDocuments = mySplitter.split(documents);
        System.out.println(JSONUtil.toJsonStr(splitDocuments));
        vectorStore.add(splitDocuments);
    }

    /**
     * 测试向量数据库 查询
     */
    @Test
    void testRegQuery() {
        List<Document> documents = vectorStore.similaritySearch("忘记了 iPhone 密码怎么办");
        System.out.println(JSONUtil.toJsonStr(documents));
    }

    /**
     * 测试向量数据库 检索并使用AI
     */
    @Test
    void testRegAndAiQuery() {
        String question = "工作时间是几点到几点";
        // 检索相关文档
        List<Document> similarDocuments = vectorStore.similaritySearch(question);
        // 构建上下文
        String context = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));
        // 构建提示词
        String SYS_RAG_PROMPT = """
                基于上下文的知识库内容回答问题：
                【上下文】
                {content}
                
                【问题】
                {question}
                
                【输出】
                如果没有查询到，请回复：不知道。
                如果差到，请回复具体的内容。不相关的近似内容不必提到。
                """;
        String finalPrompt = SYS_RAG_PROMPT.replace("{context}", context)
                .replace("{question}", question);
        String content = chatClient.prompt()
                .user(finalPrompt)
                .call()
                .content();
        System.out.println(content);
    }

    /**
     * 测试SearXng
     */
    @Test
    void testSearXng() {
        String query = "什么是土猪"; // 动态查询参数，可以根据需要修改
        String requestUrl = baseUrl + "/search?q=" + query + "&format=json&count=" + counts;

        try {
            // 使用Hutool工具类发送GET请求
            String responseJson = HttpUtil.get(requestUrl);
            // 解析JSON响应
            JSONObject jsonResponse = JSONUtil.parseObj(responseJson);

            // 获取结果数组
            JSONArray resultsArray = jsonResponse.getJSONArray("results");

            List<SearXngResult.SearchResult> searchResults = resultsArray.stream()
                    .map(item -> JSONUtil.toBean((JSONObject) item, SearXngResult.SearchResult.class))
                    .sorted((r1, r2) -> Double.compare(r2.getScore(), r1.getScore())) // 按score降序排列
                    .limit(counts) // 限制结果数量
                    .collect(Collectors.toList());
            // 创建SearXngResult对象
            SearXngResult result = new SearXngResult(query, searchResults);
            System.out.println(JSONUtil.toJsonStr(result));
        } catch (Exception e) {
            System.err.println("请求失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试SearXng+AI
     */
    @Test
    void testSearXngAI() {
        // 构建提示词
        String SYS_SEARXNG_PROMPT = """
                你是一个互联网搜索大师，请基于以下互联网返回的结果作为上下文，根据你的理解结合用户的提问综合后回答问题
                【上下文】
                {content}
                
                【问题】
                {question}
                
                【输出】
                如果没有查询到，请回复：不知道。
                如果差到，请回复具体的内容。不相关的近似内容不必提到。
                """;
        String query = "什么是土猪"; // 动态查询参数，可以根据需要修改
        String requestUrl = baseUrl + "/search?q=" + query + "&format=json&count=" + counts;
        String responseJson = HttpUtil.get(requestUrl);
        // 解析JSON响应
        JSONObject jsonResponse = JSONUtil.parseObj(responseJson);
        // 获取结果数组
        JSONArray resultsArray = jsonResponse.getJSONArray("results");

        List<SearXngResult.SearchResult> searchResults = resultsArray.stream()
                .map(item -> JSONUtil.toBean((JSONObject) item, SearXngResult.SearchResult.class))
                .sorted((r1, r2) -> Double.compare(r2.getScore(), r1.getScore())) // 按score降序排列
                .limit(counts) // 限制结果数量
                .toList();
        String context = searchResults.stream()
                .map(item -> String.format("<context>\n[来源] %s \n [摘要] %s \n </context>\n",
                        item.getUrl(), item.getContent()))
                .collect(Collectors.joining());
        String finalPrompt = SYS_SEARXNG_PROMPT.replace("{context}", context)
                .replace("{question}", query);
        String content = chatClient.prompt()
                .user(finalPrompt)
                .call()
                .content();
        System.out.println(content);
    }

    @Test
    void mcpTest() {
        System.out.println(chatClient.prompt("伦敦现在几点了")
                .call()
                .content());
    }


}