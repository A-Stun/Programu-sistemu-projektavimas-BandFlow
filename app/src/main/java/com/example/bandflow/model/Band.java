package com.example.bandflow.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity(tableName = "bands")
public class Band {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private List<Genre> genresPlaying;
    private String location;
    private int createdByUserId;
    private LocalDate creationDate;

    @Ignore
    public Band(String name, List<Genre> genresPlaying, String location, int createdByUserId, LocalDate creationDate) {
        this.name = name;
        this.genresPlaying = genresPlaying;
        this.location = location;
        this.createdByUserId = createdByUserId;
        this.creationDate = creationDate;
    }
}
