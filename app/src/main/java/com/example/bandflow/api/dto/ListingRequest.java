package com.example.bandflow.api.dto;

import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;

import lombok.Getter;
import lombok.AllArgsConstructor;
import java.util.List;

@Getter
@AllArgsConstructor
public class ListingRequest {
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
    private List<Genre> genres;
    private String location;
    private String description;
}