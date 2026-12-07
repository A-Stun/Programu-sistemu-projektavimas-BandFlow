package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "join_requests")
public class JoinRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int userId;
    private int bandId;
    private int listingId;
    @Enumerated(EnumType.STRING)
    private JoinRequestStatus status;

    public JoinRequest(int userId, int bandId, int listingId){
        this.userId = userId;
        this.bandId = bandId;
        this.listingId = listingId;
        this.status = JoinRequestStatus.PENDING;
    }
}