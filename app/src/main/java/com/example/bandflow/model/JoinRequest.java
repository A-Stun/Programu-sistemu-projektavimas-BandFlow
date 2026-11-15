package com.example.bandflow.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity(tableName = "join_requests")
public class JoinRequest {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private int bandId;
    private int listingId;
    private JoinRequestStatus status;

    @Ignore
    public JoinRequest(int userId, int bandId, int listingId) {
        this.userId = userId;
        this.bandId = bandId;
        this.listingId = listingId;
        this.status = JoinRequestStatus.PENDING;
    }
}
