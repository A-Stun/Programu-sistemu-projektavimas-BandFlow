package com.example.bandflow.data.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.UserInstrument;

import java.util.List;
@Dao
public interface UserInstrumentDao {
    @Insert
    long insert(UserInstrument userInstrument);

    @Query("SELECT * FROM user_instruments WHERE userId = :userId")
    List<UserInstrument> getInstrumentsByUserId(int userId);

    @Query("SELECT * FROM user_instruments")
    List<UserInstrument> getAllUserInstruments();


    @Query(" SELECT * FROM user_instruments WHERE userId = :userId AND instrument = :instrument LIMIT 1")
    UserInstrument getInstrumentByUserAndType(int userId, Instrument instrument);

    @Query("DELETE FROM user_instruments WHERE userId = :userId")
    void deleteInstrumentsByUserId(int userId);
}
