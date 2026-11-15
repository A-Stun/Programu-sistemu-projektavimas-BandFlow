package com.example.bandflow.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

@RunWith(AndroidJUnit4.class)
public class BandMembershipServiceTest {
    private BandFlowDatabase database;
    private BandMembershipService membershipService;

    @Before
    public void setup() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context,BandFlowDatabase.class).allowMainThreadQueries().build();
        membershipService = new BandMembershipService(database);
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void mantasCannotDeleteJonasBand() {
        User jonas = new User();
        jonas.setUsername("jonas");
        jonas.setPassword("123");
        jonas.setName("Jonas");
        jonas.setLocation("Vilnius");
        jonas.setFavouriteGenres(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        int jonasId = (int) database.userDao().insert(jonas);

        User mantas = new User();
        mantas.setUsername("mantas");
        mantas.setPassword("123");
        mantas.setName("Mantas");
        mantas.setLocation("Vilnius");
        mantas.setFavouriteGenres(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        int mantasId = (int) database.userDao().insert(mantas);

        Band band = new Band();
        band.setName("Rockers");
        band.setGenresPlaying(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        band.setLocation("Vilnius");
        band.setCreatedByUserId(jonasId);
        band.setCreationDate(LocalDate.now());
        int bandId = (int) database.bandDao().insert(band);

        boolean deleted = membershipService.deleteBand(mantasId, bandId);

        assertFalse(deleted);

        Band bandAfterAttempt = database.bandDao().getBandById(bandId);
        assertNotNull(bandAfterAttempt);
    }

    @Test
    public void mantasCannotReadJonasBandJoinRequests() {
        User jonas = new User();
        jonas.setUsername("jonas");
        jonas.setPassword("123");
        jonas.setName("Jonas");
        jonas.setLocation("Vilnius");
        jonas.setFavouriteGenres(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        int jonasId = (int) database.userDao().insert(jonas);

        User mantas = new User();
        mantas.setUsername("mantas");
        mantas.setPassword("123");
        mantas.setName("Mantas");
        mantas.setLocation("Vilnius");
        mantas.setFavouriteGenres(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        int mantasId = (int) database.userDao().insert(mantas);

        Band band = new Band();
        band.setName("Rockers");
        band.setGenresPlaying(new ArrayList<>(Arrays.asList(Genre.ROCK)));
        band.setLocation("Vilnius");
        band.setCreatedByUserId(jonasId);
        band.setCreationDate(LocalDate.now());
        int bandId = (int) database.bandDao().insert(band);

        try {
            membershipService.getJoinRequestsForBand(mantasId, bandId);
            fail("Mantas should not be able to read Jonas band's join requests");
        } catch (SecurityException e) {
            // expected
        }
    }
}