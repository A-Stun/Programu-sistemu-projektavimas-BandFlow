package com.example.bandflow.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String password;
    private String name;
    private List<Genre> favouriteGenres;
    private String location;

@Ignore
    public User(String username, String password, String name, List<Genre> favouriteGenres, String location) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.favouriteGenres = favouriteGenres;
        this.location = location;
    }
}
