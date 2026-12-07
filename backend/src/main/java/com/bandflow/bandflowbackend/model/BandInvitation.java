package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor

@Entity
@Table(name = "band_invitations")
public class BandInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int bandId;
    private int invitedUserId;
    private int invitedByUserId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status = InvitationStatus.PENDING;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
    private Instant respondedAt;
}
