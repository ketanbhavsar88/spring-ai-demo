package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IndividualMessage {
    private User user;
    private String message;
}
