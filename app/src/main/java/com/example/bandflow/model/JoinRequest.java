package com.example.bandflow.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class JoinRequest {
    private int id;
    private int userId;
    private int bandId;
    private int listingId;
    private JoinRequestStatus status;

    public JoinRequest(int userId, int bandId, int listingId) {
        this.userId = userId;
        this.bandId = bandId;
        this.listingId = listingId;
        this.status = JoinRequestStatus.PENDING;
    }
}
