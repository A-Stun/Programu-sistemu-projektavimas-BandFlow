package com.example.bandflow.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class User {
    private int id;
    private String username;
    private String password;
    private String name;
    private List<Genre> favouriteGenres;
    private String location;

    public User(String username, String password, String name, List<Genre> favouriteGenres, String location) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.favouriteGenres = favouriteGenres;
        this.location = location;
    }
}
