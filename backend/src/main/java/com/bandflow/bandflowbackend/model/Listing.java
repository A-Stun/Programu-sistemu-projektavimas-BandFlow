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
@Table(name = "listings")
public class Listing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int createdByUserId;
    private Integer bandId;
    @Enumerated(EnumType.STRING)
    private ListingType listingType;
    @Enumerated(EnumType.STRING)
    private Instrument instrument;
    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;

    @ElementCollection
    @CollectionTable(name = "listing_genres", joinColumns = @JoinColumn(name = "listing_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    private List<Genre> genres;
    private String location;
    @Column(length = 2000)
    private String description;

    public Listing(int createdByUserId, Integer bandId, ListingType listingType, Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, String description){
        this.createdByUserId = createdByUserId;
        this.bandId = bandId;
        this.listingType = listingType;
        this.instrument = instrument;
        this.experienceLevel = experienceLevel;
        this.genres = genres;
        this.location = location;
        this.description = description;
    }
}