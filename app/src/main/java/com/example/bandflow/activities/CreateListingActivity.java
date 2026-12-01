package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.ListingRequest;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateListingActivity extends AppCompatActivity {
    private Button instrumentButton;
    private Button experienceButton;
    private Button genreButton;
    private Button createListingButton;

    private EditText locationInput;
    private EditText descriptionInput;

    private int bandId = -1;

    private final List<Genre> selectedGenres = new ArrayList<>();
    private ExperienceLevel selectedExperience;
    private Instrument selectedInstrument;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_listing);
        bandId = getIntent().getIntExtra("bandId", -1);
        if (bandId == -1) {
            finish();
            return;
        }

        locationInput = findViewById(R.id.locationInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        instrumentButton = findViewById(R.id.instrumentButton);
        experienceButton = findViewById(R.id.experienceButton);
        genreButton = findViewById(R.id.genreButton);
        createListingButton = findViewById(R.id.createListingButton);

        genreButton.setOnClickListener(v -> showGenreDialog());
        experienceButton.setOnClickListener(v -> showExperienceDialog());
        instrumentButton.setOnClickListener(v -> showInstrumentDialog());
        createListingButton.setOnClickListener(v -> createListing());

        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void showInstrumentDialog() {
        Instrument[] instruments = Instrument.values();
        String[] instrumentNames = new String[instruments.length];
        for (int i = 0; i < instruments.length; i++) {
            instrumentNames[i] = instruments[i].name();
        }
        new AlertDialog.Builder(this).setTitle("Select instrument").setItems(instrumentNames, (dialog, which) -> {
                        selectedInstrument = instruments[which];
                        instrumentButton.setText(selectedInstrument.name());
                        }).show();
    }

    private void showExperienceDialog() {

        ExperienceLevel[] levels = ExperienceLevel.values();

        String[] levelNames = new String[levels.length];

        for (int i = 0; i < levels.length; i++) {
            levelNames[i] = levels[i].name();
        }

        new AlertDialog.Builder(this).setTitle("Select experience").setItems(levelNames, (dialog, which) -> {
                        selectedExperience = levels[which];
                        experienceButton.setText(selectedExperience.name());
                        }).show();
    }

    private void showGenreDialog() {
        Genre[] genres = Genre.values();
        String[] genreNames = new String[genres.length];
        boolean[] checkedItems = new boolean[genres.length];
        for (int i = 0; i < genres.length; i++) {
            genreNames[i] = genres[i].name();
            checkedItems[i] = selectedGenres.contains(genres[i]);
        }
        new AlertDialog.Builder(this).setTitle("Select genres").setMultiChoiceItems(genreNames, checkedItems, (dialog, which, isChecked) -> {
                        Genre genre = genres[which];
                        if (isChecked) {
                            if (!selectedGenres.contains(genre)) {
                                selectedGenres.add(genre);
                            }
                        } else {
                            selectedGenres.remove(genre);
                        }
            }).setPositiveButton("OK", (dialog, which) -> updateGenreButtonText()).setNegativeButton("Cancel", null).show();
    }

    private void updateGenreButtonText() {
        if (selectedGenres.isEmpty()) {
            genreButton.setText("Select genres");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < selectedGenres.size(); i++) {
            text.append(selectedGenres.get(i).name());
            if (i < selectedGenres.size() - 1) {
                text.append(", ");
            }
        }
        genreButton.setText(text.toString());
    }

    private void createListing() {
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        if (selectedInstrument == null) {
            showMessage("Select instrument");
            return;
        }
        if (selectedExperience == null) {
            showMessage("Select experience");
            return;
        }
        if (selectedGenres.isEmpty()) {
            showMessage("Select at least one genre");
            return;
        }
        if (location.isEmpty()) {
            showMessage("Enter location");
            return;
        }
        if (description.isEmpty()) {
            showMessage("Enter description");
            return;
        }

        ListingRequest request = new ListingRequest(selectedInstrument, selectedExperience, new ArrayList<>(selectedGenres), location, description);
        createListingButton.setEnabled(false);
        ApiClient.getApiService().createListing(bandId, request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                createListingButton.setEnabled(true);
                if (response.isSuccessful()) {
                    showMessage("Listing created");
                    finish();
                } else if (response.code() == 403) {
                    showMessage("You do not have permission");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                createListingButton.setEnabled(true);
                showMessage("Could not connect to server");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}