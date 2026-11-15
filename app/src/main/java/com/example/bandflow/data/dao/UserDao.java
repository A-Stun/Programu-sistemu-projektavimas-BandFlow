package com.example.bandflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.bandflow.model.User;

import java.util.List;

//Room kiekviena kart paleidus tikrina Query
@Dao //data access obejct (vieta kur surasoma kaip programa gali kalbetis su konkreciais duomenimis DB)
public interface UserDao {
    @Insert
    long insert(User user);
    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(int id);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Update
    void update(User user);
}
