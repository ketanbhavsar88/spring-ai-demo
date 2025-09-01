package com.example.demo.controller;

import com.example.demo.dto.AIGroupDiscussion;
import com.example.demo.dto.IndividualMessage;
import com.example.demo.dto.User;
import com.example.demo.dto.UserType;
import com.example.demo.service.GroupChatService;
import com.example.demo.service.PerplexityChatService;
import com.example.demo.service.PerplexityService;
import com.example.demo.service.RagExampleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin("http://localhost:3000")
public class ChatController {

    private final PerplexityService perplexityService;
    private final PerplexityChatService perplexityChatService;
    private final RagExampleService ragExampleService;
    private final GroupChatService groupChatService;

    @GetMapping("/ai/chat")
    public Map<String, Object> chat(@RequestParam(value = "message") String message) {
        return perplexityService.chatWithPerplexity(message);
    }

    @GetMapping("/ai/generate")
    public Map<String, Object> generate(@RequestParam(value = "message") String message) {
        return perplexityService.chatWithPerplexity(message);
    }

    @GetMapping("/ai/chat/{id}")
    public Map<String, Object> chatMessage(@PathVariable(value = "id") Integer id, @RequestParam(value = "message") String message) {
         return Map.of("generation", perplexityChatService.chatWithPerplexity(id, message));
//        return Map.of("generation", ragExampleService.generateWithPerplexity(message));
    }

    @PostMapping("/ai/group/chat/initiate")
    public Map<String, AIGroupDiscussion> initiateGroupChat(@RequestParam String topic) {
        User humanUser = User.builder()
                .userId(1)
                .name("Human User")
                .userType(UserType.HUMAN)
                .build();
        return Map.of("data", groupChatService.startDiscussion(topic, humanUser));
    }

    @GetMapping("/ai/group/chat/continue/{id}")
    public Map<String, IndividualMessage> continueGroupChat(@PathVariable(value = "id") Integer discussionId) {
        return Map.of("data", groupChatService.continueDiscussionBasedOnPreviousAssistance(discussionId));
    }

}
