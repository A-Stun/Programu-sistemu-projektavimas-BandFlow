package com.example.bandflow.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterRequest {
    private String username;
    private String name;
    private String location;
    private String password;
    private String confirmPassword;
}