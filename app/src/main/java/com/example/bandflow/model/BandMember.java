package com.example.bandflow.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class BandMember {
    private int id;
    private int userId;
    private int bandId;
    private BandRole role;


    public BandMember(int userId, int bandId, BandRole role) {
        this.userId = userId;
        this.bandId = bandId;
        this.role = role;
    }
}
