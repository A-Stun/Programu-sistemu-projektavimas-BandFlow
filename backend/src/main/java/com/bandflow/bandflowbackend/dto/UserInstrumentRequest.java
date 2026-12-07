package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Instrument;
import com.bandflow.bandflowbackend.model.ExperienceLevel;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class UserInstrumentRequest {

    @NotNull
    private Instrument instrument;

    @NotNull
    private ExperienceLevel experienceLevel;
}