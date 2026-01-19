package com.hutu.client.splitter;

import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.List;

/**
 * AI自定义分词器
 */
public class MySplitter extends TextSplitter {
    @Override
    protected List<String> splitText(String text) {
        return split(text);
    }

    public List<String> split(String text) {
        return List.of(text.split("\\s*\\R\\s*\\R\\s*"));
    }
}
