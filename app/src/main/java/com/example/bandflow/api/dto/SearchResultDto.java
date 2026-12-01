package com.example.bandflow.api.dto;

import com.example.bandflow.model.*;
import lombok.Getter;
import java.util.List;

@Getter
public class SearchResultDto {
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