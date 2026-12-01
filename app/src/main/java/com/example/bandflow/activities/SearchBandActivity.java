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
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.SearchResultDto;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.model.SearchResult;
import com.example.bandflow.session.SessionManager;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchBandActivity extends AppCompatActivity {

    private Instrument selectedInstrument;
    private Genre selectedGenre;
    private String selectedLocation;
    private ExperienceLevel selectedExperienceLevel;
    private BandSearchAdapter bandSearchAdapter;
    private Call<List<SearchResultDto>> searchCall;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(!SessionManager.isLoggedIn()){
            finish();
            return;
        }

        setContentView(R.layout.activity_search_band);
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
        if (listing.getBandId() == null) {
            return;
        }

        ApiClient.getApiService().sendJoinRequest(listing.getBandId(),listing.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showMessage("Join request sent");
                } else if (response.code() == 409) {
                    showMessage("Request already sent or you are already a member");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showMessage("Could not connect to server");
            }
        });
    }

    private void runSearch() {
        List<Genre> selectedGenres = new ArrayList<>();
        if (selectedGenre != null) {
            selectedGenres.add(selectedGenre);
        }
        if (searchCall != null) {
            searchCall.cancel();
        }
        searchCall = ApiClient.getApiService().searchBands(selectedInstrument, selectedExperienceLevel, selectedGenres, selectedLocation);
        searchCall.enqueue(new Callback<List<SearchResultDto>>() {

            @Override
            public void onResponse(Call<List<SearchResultDto>> call, Response<List<SearchResultDto>> response) {
                if (call != searchCall) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    List<SearchResult> results = new ArrayList<>();
                    Map<Integer, Band> bandMap = new HashMap<>();

                    for (SearchResultDto dto : response.body()) {
                        Listing listing = new Listing();

                        listing.setId(dto.getListingId());
                        listing.setBandId(dto.getBandId());
                        listing.setListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
                        listing.setInstrument(dto.getInstrument());
                        listing.setExperienceLevel(dto.getExperienceLevel());
                        listing.setGenres(dto.getGenres());
                        listing.setLocation(dto.getLocation());
                        listing.setDescription(dto.getDescription());

                        results.add(new SearchResult(listing, dto.getScore()));
                        if (dto.getBandId() != null) {
                            Band band = new Band();
                            band.setId(dto.getBandId());
                            band.setName(dto.getBandName());
                            bandMap.put(band.getId(), band);
                        }
                    }
                    bandSearchAdapter.setData(results, bandMap);
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<SearchResultDto>> call, Throwable t) {
                if (call != searchCall || call.isCanceled()) {
                    return;
                }
                showMessage("Could not connect to server");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
