package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Genre;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class BandRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotEmpty
    private List<@NotNull Genre> genresPlaying;
    @NotBlank
    @Size(max = 255)
    private String location;
}