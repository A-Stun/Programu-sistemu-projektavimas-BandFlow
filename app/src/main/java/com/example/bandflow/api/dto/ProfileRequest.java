package com.example.bandflow.api.dto;

import com.example.bandflow.model.Genre;

import lombok.Getter;
import lombok.AllArgsConstructor;
import java.util.List;

@Getter
@AllArgsConstructor
public class ProfileRequest {
    private String name;
    private String location;
    private List<Genre> favouriteGenres;
    private List<UserInstrumentDto> instruments;
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
    private String description;
    private boolean lookingForBand;
}