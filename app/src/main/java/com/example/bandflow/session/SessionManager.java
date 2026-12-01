package com.example.bandflow.session;

import com.example.bandflow.api.dto.LoginResponse;
import com.example.bandflow.model.User;

import lombok.Getter;

public class SessionManager {

    @Getter
    private static User currentUser;

    @Getter
    private static String token;

    public static void login(LoginResponse response) {
        currentUser = new User();

        currentUser.setId(response.getUserId());
        currentUser.setUsername(response.getUsername());
        currentUser.setName(response.getName());
        token = response.getToken();
    }

    public static int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : -1;
    }

    public static boolean isLoggedIn() {
        return currentUser != null && token != null;
    }

    public static void logout() {
        currentUser = null;
        token = null;
    }
}