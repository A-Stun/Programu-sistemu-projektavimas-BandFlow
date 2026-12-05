package com.example.bandflow.api.dto;

import com.example.bandflow.model.Genre;

import lombok.Getter;
import java.util.List;

@Getter
public class ProfileDto {
    private int userId;
    private String username;
    private String name;
    private String location;
    private List<Genre> favouriteGenres;
    private List<UserInstrumentDto> instruments;
    private String description;
    private boolean lookingForBand;
}