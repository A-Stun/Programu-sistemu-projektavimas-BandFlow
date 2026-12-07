package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.Genre;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ProfileRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    @Size(max = 255)
    private String location;

    @NotNull
    private List<@NotNull Genre> favouriteGenres;

    @NotNull
    private List<@NotNull @Valid UserInstrumentRequest> instruments;

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;

    @Size(max = 1000)
    private String description;

    private boolean lookingForBand;
}