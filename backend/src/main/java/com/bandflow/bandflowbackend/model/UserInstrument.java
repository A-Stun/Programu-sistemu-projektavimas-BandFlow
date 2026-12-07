package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "user_instruments")
public class UserInstrument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int userId;
    @Enumerated(EnumType.STRING)
    private Instrument instrument;
    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;


    public UserInstrument(int userId, Instrument instrument, ExperienceLevel experienceLevel){
        this.userId = userId;
        this.instrument = instrument;
        this.experienceLevel = experienceLevel;
    }
}