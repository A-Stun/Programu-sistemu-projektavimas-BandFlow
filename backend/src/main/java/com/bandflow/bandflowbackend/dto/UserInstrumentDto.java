package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Instrument;
import com.bandflow.bandflowbackend.model.ExperienceLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserInstrumentDto {
    private Instrument instrument;
    private ExperienceLevel experienceLevel;
}