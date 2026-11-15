package com.example.bandflow.data.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.bandflow.model.BandMember;

import java.util.List;

@Dao
public interface BandMemberDao {
    @Insert
    long insert(BandMember bandMember);

    @Query("SELECT * FROM band_members WHERE bandId = :bandId")
    List<BandMember> getMembersByBandId(int bandId); //kas priklauso butent tai grupei

    @Query("SELECT * FROM band_members WHERE userId = :userId")
    List<BandMember> getMembershipsByUserId(int userId); // kokioms grupems priklauso vartotojas

    @Query("SELECT * FROM band_members WHERE userId = :userId AND bandId = :bandId")
    BandMember getMembership(int userId, int bandId); // tikrinimas ar priklauso grupei

    @Query("SELECT * FROM band_members")
    List<BandMember> getAllBandMembers();

    @Query("DELETE FROM band_members WHERE userId = :userId AND bandId = :bandId")
    int deleteMembership(int userId, int bandId);

    @Query("DELETE FROM band_members WHERE bandId = :bandId")
    void deleteMembersByBandId(int bandId);
}
