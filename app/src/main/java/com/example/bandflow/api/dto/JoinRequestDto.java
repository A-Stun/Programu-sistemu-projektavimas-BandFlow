package com.example.bandflow.api.dto;

import com.example.bandflow.model.JoinRequestStatus;
import lombok.Getter;
import java.util.List;

@Getter
public class JoinRequestDto {

    private int id;
    private int userId;
    private int bandId;
    private int listingId;
    private JoinRequestStatus status;

    private String username;
    private String name;
    private List<UserInstrumentDto> instruments;
}