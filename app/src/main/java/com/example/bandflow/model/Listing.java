package com.example.bandflow.model;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Listing {
    private int id;
    private int createdByUserId;
    private Integer bandId;   //kad galetu but null naudojamas Integer
    private ListingType listingType;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
    private List<Genre> genres;
    private String location;
    private String description;

    public Listing(int createdByUserId, Integer bandId, ListingType listingType, Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, String description) {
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
