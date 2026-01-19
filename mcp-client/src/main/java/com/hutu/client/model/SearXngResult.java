package com.hutu.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * searxng结果
 */
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class SearXngResult {
    private String query;  // 搜索查询词
    private List<SearchResult> results;

    @Data
    @AllArgsConstructor
    public static class SearchResult {
        // 搜索结果的内部对象
        private String title;
        private String url;
        private String content;
        private double score;
    }


}
