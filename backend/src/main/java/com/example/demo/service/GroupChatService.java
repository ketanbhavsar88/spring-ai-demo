package com.example.demo.service;

import com.example.demo.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mistralai.MistralAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupChatService {

    private final OpenAiChatModel openAiChatModel;
    private final MistralAiChatModel mistralAiChatModel;
    private List<AIGroupDiscussion> aiGroupDiscussions = new ArrayList<>();

    private int discussionCounter = 0;

    public AIGroupDiscussion startDiscussion(String topic, User humanUser) {
        IndividualMessage userMessage = IndividualMessage.builder()
                .user(humanUser)
                .message(topic)
                .build();

        AIGroupDiscussion discussion = AIGroupDiscussion.builder()
                .discussionId(++discussionCounter)
                .topic(topic)
                .messages(new ArrayList<>(List.of(userMessage)))
                .build();

        aiGroupDiscussions.add(discussion);
        return discussion;
    }

    public void continueDiscussion(Integer discussionId) {
        AIGroupDiscussion discussion = findDiscussionById(discussionId);
        if (discussion == null) return;

        List<IndividualMessage> messages = discussion.getMessages();
        if (messages.isEmpty()) return;

        String systemPreamble = "You are participating in a formal group discussion with another AI. " +
                "Be concise, cite assumptions explicitly, and build on or challenge prior points respectfully." +
                "Make sure you response precise like a human in max 3 to 4 sentence. Do not generate lot of content." +
                "As well if opponent is positive you need to be negative and vice a versa if opponent is negative then you need be at positive side. ";

        // 1) AI-1 responds to the last message in history
        String lastContent = messages.get(messages.size() - 1).getMessage();
        String ai1Reply = callOpenAiModel(messages, lastContent, systemPreamble);
        IndividualMessage ai1Msg = IndividualMessage.builder()
                .user(createAiUser(1))
                .message(ai1Reply)
                .build();
        messages.add(ai1Msg);

        // 2) AI-2 responds to AI-1's message
        String ai2Reply = callMistralAiModel(messages, ai1Reply, systemPreamble);
        IndividualMessage ai2Msg = IndividualMessage.builder()
                .user(createAiUser(2))
                .message(ai2Reply)
                .build();
        messages.add(ai2Msg);
    }

    public IndividualMessage continueDiscussionBasedOnPreviousAssistance(Integer discussionId) {
        AIGroupDiscussion discussion = findDiscussionById(discussionId);
        if (discussion == null) return null;

        List<IndividualMessage> messages = discussion.getMessages();
        if (messages.isEmpty()) return null;

        String systemPreamble = "You are participating in a formal group discussion with another AI. " +
                                "Be concise, cite assumptions explicitly, and build on or challenge prior points respectfully." +
                                "Make sure you response precise like a human in max 3 to 4 sentence. Do not generate lot of content." +
                                "As well if opponent is positive you need to be negative and vice a versa if opponent is negative then you need be at positive side. " +
                                "Do not include any citations or references in your response.";

        var lastAssistance = messages.get(messages.size() - 1).getUser().getAssistant();
        String lastContent = messages.get(messages.size() - 1).getMessage();

        if (lastAssistance == Assistant.MISTRAL) {
            // 1) AI-1 responds to the last message in history
            String ai1Reply = callOpenAiModel(messages, lastContent, systemPreamble);
            IndividualMessage ai1Msg = IndividualMessage.builder()
                    .user(createAiUser(1))
                    .message(ai1Reply)
                    .build();
            messages.add(ai1Msg);
        } else {
            // 2) AI-2 responds to AI-1's message
            String ai2Reply = callMistralAiModel(messages, lastContent, systemPreamble);
            IndividualMessage ai2Msg = IndividualMessage.builder()
                    .user(createAiUser(2))
                    .message(ai2Reply)
                    .build();
            messages.add(ai2Msg);
        }
        return messages.get(messages.size() - 1);
    }


    private AIGroupDiscussion findDiscussionById(int id) {
        return aiGroupDiscussions.stream()
                .filter(d -> d.getDiscussionId() == id)
                .findFirst()
                .orElse(null);
    }

    private User createAiUser(int modelNumber) {
        if (modelNumber == 1) {
            return User.builder()
                    .userId(1001)
                    .name("OpenAI Model")
                    .userType(UserType.AI_MODEL)
                    .assistant(Assistant.PERPLEXITY)
                    .build();
        } else {
            return User.builder()
                    .userId(1002)
                    .name("Mistral AI Model")
                    .userType(UserType.AI_MODEL)
                    .assistant(Assistant.MISTRAL)
                    .build();
        }
    }

    private Prompt buildPromptFromMessages(List<IndividualMessage> history, String systemPreamble, Assistant forAssistant) {
        List<Message> promptMessages = new ArrayList<>();

//        if (systemPreamble != null && !systemPreamble.isBlank()) {
//            promptMessages.add(new SystemMessage(systemPreamble));
//        }

        for (IndividualMessage im : history) {
            String content = im.getMessage();
            User user = im.getUser();

            if (user.getUserType() == UserType.HUMAN) {
                promptMessages.add(new SystemMessage(systemPreamble + " Your topic is " + content));
            } else if (user.getUserType() == UserType.AI_MODEL) {
                if (user.getAssistant() == Assistant.PERPLEXITY) {
                    // When this message is being sent as User role in the other AI's prompt,
                    // prefix to distinguish role for the receiving AI
                    if (user.getAssistant() == forAssistant) {
                        promptMessages.add(new AssistantMessage(content));
                    } else {
                        promptMessages.add(new UserMessage(content));
                    }

                } else if (user.getAssistant() == Assistant.MISTRAL) {
                    if (user.getAssistant() == forAssistant) {
                        promptMessages.add(new AssistantMessage(content));
                    } else {
                        promptMessages.add(new UserMessage(content));
                    }
                }
                // Note: The responding AI's own messages are AssistantMessages when returned by that AI
            }
        }
        return new Prompt(promptMessages);
    }


    private String callOpenAiModel(List<IndividualMessage> history, String latestUserContent, String systemPreamble) {
        Prompt prompt = buildPromptFromMessages(history, systemPreamble, Assistant.PERPLEXITY);

        ChatResponse response = openAiChatModel.call(prompt);
        return extractContent(response);
    }

    private String callMistralAiModel(List<IndividualMessage> history, String latestUserContent, String systemPreamble) {
        Prompt prompt = buildPromptFromMessages(history, systemPreamble, Assistant.MISTRAL);

        ChatResponse response = mistralAiChatModel.call(prompt);
        return extractContent(response);
    }

    private String extractContent(ChatResponse response) {
        if (response == null || response.getResult() == null) return "";
        Generation gen = response.getResult();
        if (gen.getOutput() == null) return "";
        String content = gen.getOutput().getText();
        return content != null ? content : "";
    }

    public AIGroupDiscussion getDiscussionByDiscussionId(Integer discussionId) {
        return aiGroupDiscussions.stream()
                .filter(discussion -> discussion.getDiscussionId().equals(discussionId))
                .findFirst()
                .orElse(null);
    }


}
