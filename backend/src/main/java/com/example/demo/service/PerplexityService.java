package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PerplexityService {

    private final OpenAiChatModel openAiChatModel;

    public Map<String, Object> chatWithPerplexity(String question) {
        return Map.of("generation", openAiChatModel.call(question));
    }

    public Map<String, Object> generateWithPerplexity(String question) {
        String result = ChatClient.create(openAiChatModel)
                .prompt()
                .user(question)
                .call()
                .content();
        return Map.of("generation", result);
    }
}

