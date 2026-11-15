package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.Genre;
import com.example.bandflow.session.SessionManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateBandActivity extends AppCompatActivity {
    private int bandId = -1;
    private Button genreButton;
    private EditText bandNameInput;
    private EditText locationInput;

    private BandFlowDatabase database;
    private ExecutorService executor;
    private final List<Genre> selectedGenres = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bandId = getIntent().getIntExtra("bandId", -1);

        setContentView(R.layout.activity_create_band);
        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        genreButton = findViewById(R.id.genreButton);
        genreButton.setOnClickListener(v -> showGenreDialog());

        bandNameInput = findViewById(R.id.bandNameInput);
        locationInput = findViewById(R.id.locationInput);

        bandNameInput = findViewById(R.id.bandNameInput);
        locationInput = findViewById(R.id.locationInput);
        genreButton = findViewById(R.id.genreButton);
        Button createBandButton = findViewById(R.id.createBandButton);
        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        createBandButton.setOnClickListener(v ->
                createBand()
        );

        TextView formTitleText = findViewById(R.id.formTitleText);
        if (bandId != -1) {
            formTitleText.setText("Edit Band");
            createBandButton.setText("Save Changes");
            loadBandForEditing(bandId);
        }

    }

    private void loadBandForEditing(int bandId) {
        executor.execute(() -> {
            Band band = database.bandDao().getBandById(bandId);
            if(band == null){
                runOnUiThread(this::finish);
                return;
            }

            runOnUiThread(() -> {
                bandNameInput.setText(band.getName());
                locationInput.setText(band.getLocation());
                selectedGenres.clear();
                selectedGenres.addAll(band.getGenresPlaying());
                updateGenreButtonText();
            });
        });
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
                        }
                ).setPositiveButton("OK", (dialog, which) ->
                                updateGenreButtonText()
                ).setNegativeButton("Cancel", null).show();
    }

    private void updateGenreButtonText() {
        if (selectedGenres.isEmpty()) {
            genreButton.setText("Select genres");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Genre genre : selectedGenres) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(genre.name());
        }
        genreButton.setText(text.toString());
    }

    private void createBand() {
        String name = bandNameInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Enter band name", Toast.LENGTH_SHORT).show();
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

        executor.execute(() -> {
            if(bandId == -1){
                Band band = new Band();
                band.setName(name);
                band.setGenresPlaying(new ArrayList<>(selectedGenres));
                band.setLocation(location);
                band.setCreatedByUserId(SessionManager.getCurrentUserId());
                band.setCreationDate(LocalDate.now());
                database.bandDao().insert(band);
                runOnUiThread(() -> {
                    Toast.makeText(CreateBandActivity.this, "Band created", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
            else{
                Band band = database.bandDao().getBandById(bandId);
                if (band == null){
                    return;
                }
                band.setName(name);
                band.setGenresPlaying(new ArrayList<>(selectedGenres));
                band.setLocation(location);
                database.bandDao().update(band);
                runOnUiThread(() -> {
                    Toast.makeText(CreateBandActivity.this, "Band information updated", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }
}