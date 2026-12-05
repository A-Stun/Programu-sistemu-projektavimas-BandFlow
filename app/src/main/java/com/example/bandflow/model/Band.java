package com.example.bandflow.model;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class Band {
    private int id;
    private String name;
    private List<Genre> genresPlaying;
    private String location;
    private int createdByUserId;
    private LocalDate creationDate;

    public Band(String name, List<Genre> genresPlaying, String location, int createdByUserId, LocalDate creationDate) {
        this.name = name;
        this.genresPlaying = genresPlaying;
        this.location = location;
        this.createdByUserId = createdByUserId;
        this.creationDate = creationDate;
    }
}
