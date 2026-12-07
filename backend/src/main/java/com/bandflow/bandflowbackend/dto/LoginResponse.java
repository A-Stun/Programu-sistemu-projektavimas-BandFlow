package com.bandflow.bandflowbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private int userId;
    private String username;
    private String name;
    private String token;
}
