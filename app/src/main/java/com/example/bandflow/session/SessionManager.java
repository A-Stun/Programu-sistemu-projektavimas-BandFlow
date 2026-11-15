package com.example.bandflow.session;

import com.example.bandflow.model.User;

import lombok.Getter;

public class SessionManager {
    @Getter
    private static User currentUser;
    public static void login(User user){
        currentUser = user;
    }
    public static int getCurrentUserId(){
        return currentUser != null ? currentUser.getId() : -1;
    }
    public static boolean isLoggedIn(){
        return currentUser != null;
    }
    public static void logout(){
        currentUser = null;
    }
}
