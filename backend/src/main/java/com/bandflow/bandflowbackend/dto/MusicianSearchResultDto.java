package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Genre;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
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