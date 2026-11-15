package com.example.bandflow.data.seed;

import android.content.Context;
import android.util.Log;

import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.model.User;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DemoDataSeeder {
    public static void seedIfEmpty(Context context) {
        BandFlowDatabase database = BandFlowDatabase.getInstance(context);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            if (!database.userDao().getAllUsers().isEmpty()) {
                Log.d("BandFlowSeed", "Demo data already exists");
                executor.shutdown();
                return;
            }

            User jonas = new User("jonas", "123", "Jonas", Arrays.asList(Genre.ROCK, Genre.METAL), "Vilnius");
            User mantas = new User("mantas", "123", "Mantas", Arrays.asList(Genre.ROCK), "Vilnius");
            long jonasId = database.userDao().insert(jonas);
            long mantasId = database.userDao().insert(mantas);

            Band rockers = new Band("Rockers", Arrays.asList(Genre.ROCK, Genre.METAL), "Vilnius", (int) jonasId, LocalDate.now());
            long rockersId = database.bandDao().insert(rockers);

            Listing rockersListing = new Listing((int) jonasId, (int) rockersId, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK, Genre.METAL), "Vilnius", "Rockers ieško gitaristo");
            database.listingDao().insert(rockersListing);

            Log.d("BandFlowSeed", "Jonas id=" + jonasId + ", Mantas id=" + mantasId + ", Rockers id=" + rockersId + ", Rockers creator=" + jonasId);
            executor.shutdown();
        });
    }
}
