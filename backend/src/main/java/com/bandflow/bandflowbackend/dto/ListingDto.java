package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.*;
import lombok.Getter;
import lombok.AllArgsConstructor;

import java.util.List;

@Getter
@AllArgsConstructor
public class ListingDto {
    private int listingId;
    private Integer bandId;
    private int createdByUserId;
    private ListingType listingType;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
    private List<Genre> genres;
    private String location;
    private String description;
}