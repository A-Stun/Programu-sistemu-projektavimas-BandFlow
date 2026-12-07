package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.ExperienceLevel;
import com.bandflow.bandflowbackend.model.Genre;
import com.bandflow.bandflowbackend.model.Instrument;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class SearchResultDto{
    private int listingId;
    private Integer bandId;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
    private List<Genre> genres;
    private String location;
    private String description;
    private int score;
    private String bandName;
}