package com.example.bandflow.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity(tableName = "listings")
public class Listing {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int createdByUserId;
    private Integer bandId;   //kad galetu but null naudojamas Integer
    private ListingType listingType;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
    private List<Genre> genres;
    private String location;
    private String description;

    @Ignore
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
