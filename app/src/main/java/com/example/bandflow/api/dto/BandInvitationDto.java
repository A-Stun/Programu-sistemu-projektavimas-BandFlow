package com.example.bandflow.api.dto;

import com.example.bandflow.model.InvitationStatus;
import lombok.Getter;

@Getter
public class BandInvitationDto {

    private int id;
    private int bandId;
    private String bandName;
    private String bandLocation;
    private int invitedUserId;
    private int invitedByUserId;
    private String invitedByName;
    private InvitationStatus status;
    private String createdAt;
    private String respondedAt;
}