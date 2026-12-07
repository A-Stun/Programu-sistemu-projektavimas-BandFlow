package com.bandflow.bandflowbackend.model;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "band_members", uniqueConstraints = {@UniqueConstraint(name = "uk_band_member_user_band", columnNames = {"user_id", "band_id"})}
)
public class BandMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int userId;
    private int bandId;
    @Enumerated(EnumType.STRING)
    private BandRole role;

    public BandMember(int userId, int bandId, BandRole role){
        this.userId = userId;
        this.bandId = bandId;
        this.role = role;
    }
}