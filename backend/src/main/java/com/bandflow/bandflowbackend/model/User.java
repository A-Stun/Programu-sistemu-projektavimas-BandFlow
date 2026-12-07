package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false)
    private String password;
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false)
    private boolean lookingForBand = false;

    @ElementCollection
    @CollectionTable(name = "user_favourite_genres", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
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