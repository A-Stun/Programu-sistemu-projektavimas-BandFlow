package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ListingRequest {
    @NotNull
    private Instrument instrument;
    @NotNull
    private ExperienceLevel experienceLevel;
    @NotEmpty
    private List<@NotNull Genre> genres;
    @NotBlank
    @Size(max = 255)
    private String location;
    @NotBlank
    @Size(max = 2000)
    private String description;
}