package com.example.demo.service;

import com.example.demo.dto.AIMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PerplexityChatService {

    private final OpenAiChatModel openAiChatModel;
    private final List<AIMessage> allMessages = new ArrayList<>();

    public String chatWithPerplexity(Integer id, String question) {
        var chatPrompt  = buildAndLoadChatPromptWithNewQuestion(id, question);

        // Call the AI model
        ChatResponse response = openAiChatModel.call(chatPrompt);

        // Extract AI reply
        Generation generation = response.getResult();
        var aiReply = generation.getOutput().getText();

        // Save assistant reply to history
        AIMessage aiMessage = findOrCreateAIMessage(id);
        aiMessage.getMessages().add(new AssistantMessage(aiReply));

        return aiReply;
    }

    // This is build and return chat pompt.
    private Prompt buildAndLoadChatPromptWithNewQuestion(Integer id, String question) {
        AIMessage aiMessage = findOrCreateAIMessage(id);

        // Add user question to conversation
        aiMessage.getMessages().add(new UserMessage(question));

        // Build prompt from all previous messages
        return new Prompt(aiMessage.getMessages());
    }

    /**
     * Find existing chat history or create a new one for the user
     */
    private AIMessage findOrCreateAIMessage(final Integer id) {
        return allMessages.stream()
                .filter(msg -> msg.getUniqueId().equals(id))
                .findFirst()
                .orElseGet(() -> {
                    AIMessage newMsg = AIMessage.builder()
                            .uniqueId(id != null ? id : getNextIntId())
                            .messages(new ArrayList<>(List.of(SystemMessage.builder().text("You are helpful assistance. Respond without any citations, references, or numbers.").build())))
                            .build();
                    allMessages.add(newMsg);
                    return newMsg;
                });
    }

    // Find the latest int id and return.
    private Integer getNextIntId() {
        return allMessages.stream().mapToInt(AIMessage::getUniqueId).max().orElse(0) + 1;
    }

}
