package com.example.bandflow.service;

import com.example.bandflow.data.dao.UserDao;
import com.example.bandflow.model.User;

public class AuthService {
    private final UserDao userDao;
    public AuthService(UserDao  userDao){
        this.userDao = userDao;
    }

    public User login(String username, String password){
        User user = userDao.getUserByUsername(username);
        if(user == null){
            return null;
        }
        if(!user.getPassword().equals(password)){
            return null;
        }
        return user;
    }
}
