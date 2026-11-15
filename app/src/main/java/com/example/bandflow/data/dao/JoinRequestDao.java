package com.example.bandflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.bandflow.model.JoinRequest;
import com.example.bandflow.model.JoinRequestStatus;

import java.util.List;

@Dao
public interface JoinRequestDao {
    @Insert
    long insert(JoinRequest joinRequest);
    @Update
    void update(JoinRequest joinRequest);
    @Query("SELECT * FROM join_requests WHERE id = :id")
    JoinRequest getJoinRequestById(int id);
    @Query("SELECT * FROM join_requests WHERE userId = :userId")
    List<JoinRequest> getRequestsByUserId(int userId);
    @Query("SELECT * FROM join_requests WHERE bandId = :bandId")
    List<JoinRequest> getRequestsByBandId(int bandId);
    @Query("SELECT * FROM join_requests WHERE listingId = :listingId")
    List<JoinRequest> getRequestsByListingId(int listingId);
    @Query("SELECT * FROM join_requests")
    List<JoinRequest> getAllJoinRequests();
    @Query("SELECT * FROM join_requests WHERE bandId = :bandId AND status = :status")
    List<JoinRequest> getRequestsByBandAndStatus(int bandId, JoinRequestStatus status);

    @Query("SELECT * FROM join_requests WHERE userId = :userId AND bandId = :bandId AND status = :status LIMIT 1")
    JoinRequest getRequestByUserBandAndStatus(int userId, int bandId, JoinRequestStatus status);

    @Query("DELETE FROM join_requests WHERE bandId = :bandId")
    void deleteRequestsByBandId(int bandId);
}
