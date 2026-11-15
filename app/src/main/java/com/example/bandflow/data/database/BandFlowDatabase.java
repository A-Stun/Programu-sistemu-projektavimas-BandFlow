package com.example.bandflow.data.database;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.bandflow.data.Converters;
import com.example.bandflow.data.dao.BandMemberDao;
import com.example.bandflow.data.dao.JoinRequestDao;
import com.example.bandflow.data.dao.ListingDao;
import com.example.bandflow.data.dao.UserInstrumentDao;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.JoinRequest;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.User;
import com.example.bandflow.data.dao.UserDao;
import com.example.bandflow.data.dao.BandDao;
import com.example.bandflow.model.UserInstrument;

import java.util.List;

@Database(entities = {User.class, Band.class, UserInstrument.class, BandMember.class, Listing.class, JoinRequest.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class BandFlowDatabase extends RoomDatabase {

    private static BandFlowDatabase instance;
    public abstract UserDao userDao();
    public abstract BandDao bandDao();
    public abstract UserInstrumentDao userInstrumentDao();
    public abstract BandMemberDao bandMemberDao();
    public abstract ListingDao listingDao();
    public abstract JoinRequestDao joinRequestDao();
    public static synchronized BandFlowDatabase getInstance(Context context){
        if(instance == null){
            instance = Room.databaseBuilder(context.getApplicationContext(),BandFlowDatabase.class,"bandflow_database").build();
        }
        return instance;
    }
}
