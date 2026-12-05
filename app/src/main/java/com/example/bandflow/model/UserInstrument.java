package com.example.bandflow.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserInstrument {
    private int id;
    private int userId;
    private Instrument instrument;
    private ExperienceLevel experienceLevel;

    public UserInstrument(int userId, Instrument instrument, ExperienceLevel experienceLevel) {
        this.userId = userId;
        this.instrument = instrument;
        this.experienceLevel = experienceLevel;
    }
}
