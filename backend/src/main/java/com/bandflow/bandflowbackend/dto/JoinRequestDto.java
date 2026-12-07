package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.JoinRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class JoinRequestDto {
    private int id;
    private int userId;
    private int bandId;
    private int listingId;
    private JoinRequestStatus status;


    private String username;
    private String name;
    private List<UserInstrumentDto> instruments;

    public JoinRequestDto(int id, int userId, int bandId, int listingId, JoinRequestStatus status) {
    }
}