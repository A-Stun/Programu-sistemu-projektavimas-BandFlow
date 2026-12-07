package com.bandflow.bandflowbackend.dto;

import com.bandflow.bandflowbackend.model.InvitationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class BandInvitationDto {
    private int id;
    private int bandId;
    private String bandName;
    private String bandLocation;
    private int invitedUserId;
    private int invitedByUserId;
    private String invitedByName;
    private InvitationStatus status;
    private Instant createdAt;
    private Instant respondedAt;
}