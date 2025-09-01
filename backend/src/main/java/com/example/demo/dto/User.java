package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class User {
    private Integer userId;
    private String name;
    private UserType userType;
    private Assistant assistant;
}
