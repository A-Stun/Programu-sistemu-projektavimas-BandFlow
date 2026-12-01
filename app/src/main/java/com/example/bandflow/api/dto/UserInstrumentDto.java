package com.example.bandflow.api.dto;

import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.ExperienceLevel;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class UserInstrumentDto {

    private Instrument instrument;
    private ExperienceLevel experienceLevel;
}