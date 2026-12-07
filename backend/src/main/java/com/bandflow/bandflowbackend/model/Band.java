package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bands")
public class Band {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    @ElementCollection // kad saugot zanru sarasa
    @CollectionTable(name = "band_genres", joinColumns = @JoinColumn(name = "band_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    private List<Genre> genresPlaying;

    private String location;
    private int createdByUserId;
    private LocalDate creationDate;

    public Band(String name, List<Genre> genresPlaying, String location, int createdByUserId, LocalDate creationDate){
        this.name = name;
        this.genresPlaying = genresPlaying;
        this.location = location;
        this.createdByUserId = createdByUserId;
        this.creationDate = creationDate;
    }
}