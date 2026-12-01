package com.example.bandflow.api.dto;

import com.example.bandflow.model.Genre;

import lombok.Getter;
import lombok.AllArgsConstructor;
import java.util.List;

@Getter
@AllArgsConstructor
public class BandRequest {

    private String name;
    private List<Genre> genresPlaying;
    private String location;
}