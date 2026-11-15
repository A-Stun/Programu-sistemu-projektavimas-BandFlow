package com.example.bandflow.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.BandSearchAdapter;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.JoinRequest;
import com.example.bandflow.model.JoinRequestStatus;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.model.SearchResult;
import com.example.bandflow.service.SearchService;
import com.example.bandflow.session.SessionManager;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchBandActivity extends AppCompatActivity {

    private Instrument selectedInstrument;
    private Genre selectedGenre;
    private String selectedLocation;
    private ExperienceLevel selectedExperienceLevel;
    private BandSearchAdapter bandSearchAdapter;
    private BandFlowDatabase database;
    private SearchService searchService;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(!SessionManager.isLoggedIn()){
            finish();
            return;
        }

        setContentView(R.layout.activity_search_band);
        database = BandFlowDatabase.getInstance(this);
        searchService = new SearchService();
        executor = Executors.newSingleThreadExecutor();
        RecyclerView bandRecyclerView = findViewById(R.id.bandRecyclerView);

        bandSearchAdapter = new BandSearchAdapter(new ArrayList<>(),new HashMap<>());
        bandRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bandRecyclerView.setAdapter(bandSearchAdapter);

        bandSearchAdapter.setOnJoinRequestClickListener(
                listing -> sendJoinRequest(listing)
        );
        
        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        Chip instrumentChip = findViewById(R.id.instrumentChip);

        instrumentChip.setOnClickListener(v -> {
            Instrument[] instruments = Instrument.values();
            String[] instrumentNames = new String[instruments.length];
            for(int i=0;i<instruments.length; i++){
                instrumentNames[i] = instruments[i].name();
            }
            new AlertDialog.Builder(SearchBandActivity.this).setTitle("Choose an instrument").setItems(instrumentNames, (dialog, which) -> {
                selectedInstrument = instruments[which];
                instrumentChip.setText(selectedInstrument.name());
                instrumentChip.setChecked(true);
                runSearch();
            }).show();
        });

        Chip genreChip = findViewById(R.id.genreChip);

        genreChip.setOnClickListener(v -> {
            Genre[] genres = Genre.values();
            String[] genreNames = new String[genres.length];

            for(int i=0;i<genres.length;i++){
                genreNames[i] = genres[i].name();
            }

            new AlertDialog.Builder(SearchBandActivity.this).setTitle("Choose genre").setItems(genreNames, (dialog, which) -> {
                selectedGenre = genres[which];
                genreChip.setText(selectedGenre.name());
                genreChip.setChecked(true);
                runSearch();
            }).show();
        });

        Chip experienceChip = findViewById(R.id.experienceChip);

        experienceChip.setOnClickListener(v -> {
            ExperienceLevel[] levels = ExperienceLevel.values();
            String[] levelNames = new String[levels.length];

            for (int i = 0; i < levels.length; i++) {
                levelNames[i] = levels[i].name();
            }

            new AlertDialog.Builder(SearchBandActivity.this).setTitle("Choose experience level").setItems(levelNames, (dalog, which) -> {
                ExperienceLevel selectedLevel = levels[which];
                selectedExperienceLevel = levels[which];
                experienceChip.setText(selectedLevel.name());
                experienceChip.setChecked(true);
                runSearch();
            }).show();
        });

        Chip locationChip = findViewById(R.id.locationChip);

        locationChip.setOnClickListener(v -> {
            EditText locationInput = new EditText(SearchBandActivity.this);
            locationInput.setHint("Enter city");

            new AlertDialog.Builder(SearchBandActivity.this).setTitle("Choose location").setView(locationInput).setPositiveButton("OK", (dialog, which) -> {
                String location = locationInput.getText().toString().trim();
                if(!location.isEmpty()){
                    selectedLocation = location;
                    locationChip.setText(location);
                    locationChip.setChecked(true);
                    runSearch();
                }
            }).setNegativeButton("Cancel", null).show();
        });

        TextView clearFilterstext = findViewById(R.id.clearFiltersText);

        clearFilterstext.setOnClickListener(v -> {
            selectedInstrument = null;
            selectedGenre = null;
            selectedLocation = null;
            selectedExperienceLevel = null;

            instrumentChip.setText("Instrument");
            genreChip.setText("Genre");
            locationChip.setText("Location");
            experienceChip.setText("Level");

            instrumentChip.setChecked(false);
            genreChip.setChecked(false);
            locationChip.setChecked(false);
            experienceChip.setChecked(false);
            runSearch();
        });
        runSearch();
    }

    private void sendJoinRequest(Listing listing) {
        int currentUserId = SessionManager.getCurrentUserId();
        if (listing.getBandId() == null) {
            return;
        }
        int bandId = listing.getBandId();
        executor.execute(() -> {
            BandMember existingMember = database.bandMemberDao().getMembership(currentUserId,bandId);
            if(existingMember != null){
                runOnUiThread(() ->
                        Toast.makeText(SearchBandActivity.this, "You are already a member of this band", Toast.LENGTH_SHORT).show()
                );
                return;
            }
            JoinRequest existingRequest = database.joinRequestDao().getRequestByUserBandAndStatus(currentUserId,bandId, JoinRequestStatus.PENDING);
            if(existingRequest != null){
                runOnUiThread(() ->
                        Toast.makeText(SearchBandActivity.this, "Join request already sent", Toast.LENGTH_SHORT).show()
                );
                return;
            }
            JoinRequest joinRequest = new JoinRequest(currentUserId, bandId, listing.getId());
            database.joinRequestDao().insert(joinRequest);
            runOnUiThread(() ->
                    Toast.makeText(SearchBandActivity.this, "Join request sent", Toast.LENGTH_SHORT).show()
            );
        });
    }

    private void runSearch(){
        executor.execute(() -> {
            List<Listing> listings = database.listingDao().getListingsByType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
            List<Genre> selectedGenres = new ArrayList<>();
            if(selectedGenre != null){
                selectedGenres.add(selectedGenre);
            }

            List<SearchResult> results = searchService.searchBands(listings,selectedInstrument,selectedExperienceLevel,selectedGenres,selectedLocation,SessionManager.getCurrentUserId());
            List<Band> bands = database.bandDao().getAllBands();
            Map<Integer, Band> bandMap = new HashMap<>();
            for(Band band : bands){
                bandMap.put(band.getId(), band);
            }
            Log.d("SearchBandActivity","Paieskos rezultatu: " + results.size());
            for(SearchResult result : results){
                Log.d("SearchBandActivity","Listing ID: " + result.getListing().getId() + ", score: " + result.getScore());
            }
            runOnUiThread(() -> {
                bandSearchAdapter.setData(results, bandMap);
            });
        });
    }
}
