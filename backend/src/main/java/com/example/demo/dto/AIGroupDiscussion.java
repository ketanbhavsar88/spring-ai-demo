package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AIGroupDiscussion {
    private Integer discussionId;
    private String topic;
    private List<IndividualMessage> messages;
}

