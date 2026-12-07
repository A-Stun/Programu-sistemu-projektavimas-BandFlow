package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Genre;
import lombok.Getter;
import lombok.AllArgsConstructor;

import java.util.List;

@Getter
@AllArgsConstructor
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