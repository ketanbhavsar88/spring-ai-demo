package com.example.demo.dto;


import lombok.Builder;
import lombok.Data;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

@Data
@Builder
public class AIMessage {
    private Integer uniqueId;
    private List<Message> messages;
}
