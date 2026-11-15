package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateListingActivity extends AppCompatActivity {
    private Button instrumentButton;
    private Button experienceButton;
    private Button genreButton;

    private EditText locationInput;
    private EditText descriptionInput;

    private BandFlowDatabase database;
    private ExecutorService executor;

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
        Button createListingButton = findViewById(R.id.createListingButton);

        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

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
            Toast.makeText(this, "Select instrument", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedExperience == null) {
            Toast.makeText(this, "Select experience", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedGenres.isEmpty()) {
            Toast.makeText(this, "Select at least one genre", Toast.LENGTH_SHORT).show();
            return;
        }
        if (location.isEmpty()) {
            Toast.makeText(this, "Enter location", Toast.LENGTH_SHORT).show();
            return;
        }
        if (description.isEmpty()) {
            Toast.makeText(this, "Enter description", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            Listing listing = new Listing();
            listing.setCreatedByUserId(SessionManager.getCurrentUserId());
            listing.setBandId(bandId);
            listing.setListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
            listing.setInstrument(selectedInstrument);
            listing.setExperienceLevel(selectedExperience);
            listing.setGenres(new ArrayList<>(selectedGenres));
            listing.setLocation(location);
            listing.setDescription(description);

            database.listingDao().insert(listing);
            runOnUiThread(() -> {
                Toast.makeText(CreateListingActivity.this, "Listing created", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}