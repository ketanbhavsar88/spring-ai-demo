package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RagExampleService {

    private final VectorStore vectorStore;
    private final OpenAiChatModel openAiChatModel;

    public String generateWithPerplexity(String question) {

        List<Document> similarDocuments = vectorStore
                .similaritySearch(SearchRequest.builder().query(question)
                        .topK(2).build());
        List<String> contentList = similarDocuments.stream()
                .map(Document::getText)
                .toList();

        return ChatClient.create(openAiChatModel)
                .prompt()
                .user(us ->
                        us.text("You are a good data extractor from the given information and can answer for the given question. \ninformation: {information} \nquestion: {question}")
                                .param("information", String.join("\n", contentList))
                                .param("question", question))
                .call()
                .content();
    }

}
