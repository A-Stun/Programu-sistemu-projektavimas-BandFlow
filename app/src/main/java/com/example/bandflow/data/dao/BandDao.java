package com.example.bandflow.data.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.bandflow.model.Band;

import java.util.List;

@Dao
public interface BandDao {
    @Insert
    long insert(Band band);

    @Query("SELECT * FROM bands")
    List<Band> getAllBands();

    @Query("SELECT * FROM bands WHERE id = :id")
    Band getBandById(int id);

    @Query("SELECT * FROM bands WHERE createdByUserId = :userId")
    List<Band> getBandsCreatedByUser(int userId);

    @Update
    void update(Band band);

    @Query("DELETE FROM bands WHERE id = :bandId")
    int deleteBandById(int bandId);
}
