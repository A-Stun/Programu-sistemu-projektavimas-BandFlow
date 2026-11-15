package com.example.bandflow.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

@Entity(tableName = "band_members")
public class BandMember {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private int bandId;
    private BandRole role;

    @Ignore
    public BandMember(int userId, int bandId, BandRole role) {
        this.userId = userId;
        this.bandId = bandId;
        this.role = role;
    }
}
