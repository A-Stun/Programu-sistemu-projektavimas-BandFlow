package com.example.bandflow.api.dto;

import lombok.Getter;

@Getter
public class LoginResponse {

    private int userId;
    private String username;
    private String name;
    private String token;
}