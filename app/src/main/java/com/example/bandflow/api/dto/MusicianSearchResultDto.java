package com.example.bandflow.api.dto;

import com.example.bandflow.model.Genre;
import lombok.Getter;

import java.util.List;

@Getter
public class MusicianSearchResultDto {

    private int userId;
    private String username;
    private String name;
    private String location;
    private String description;
    private List<Genre> favouriteGenres;
    private List<UserInstrumentDto> instruments;
    private int score;
}