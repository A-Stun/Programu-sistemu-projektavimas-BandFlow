package com.example.bandflow.api.dto;

import com.example.bandflow.model.Genre;
import com.example.bandflow.model.BandRole;

import lombok.Getter;
import java.util.List;

@Getter
public class BandDto {
    private int id;
    private String name;
    private List<Genre> genresPlaying;
    private String location;
    private int createdByUserId;
    private String creationDate;
    private BandRole role;
    private boolean creator;
}