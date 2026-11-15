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
@Entity(tableName = "user_instruments")
public class UserInstrument {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;

    @Ignore
    public UserInstrument(int userId, Instrument instrument, ExperienceLevel experienceLevel) {
        this.userId = userId;
        this.instrument = instrument;
        this.experienceLevel = experienceLevel;
    }
}
