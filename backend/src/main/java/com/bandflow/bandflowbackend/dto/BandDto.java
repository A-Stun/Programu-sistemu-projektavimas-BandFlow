package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.BandRole;
import com.bandflow.bandflowbackend.model.Genre;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class BandDto {
    private int id;
    private String name;
    private List<Genre> genresPlaying;
    private String location;
    private int createdByUserId;
    private LocalDate creationDate;
    private BandRole role;
    private boolean creator;
}