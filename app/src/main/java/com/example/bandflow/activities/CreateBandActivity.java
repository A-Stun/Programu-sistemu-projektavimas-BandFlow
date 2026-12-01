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
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandDto;
import com.example.bandflow.api.dto.BandRequest;
import com.example.bandflow.model.Genre;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateBandActivity extends AppCompatActivity {
    private int bandId = -1;
    private Button genreButton;
    private EditText bandNameInput;
    private EditText locationInput;
    private Button createBandButton;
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
        createBandButton = findViewById(R.id.createBandButton);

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
        createBandButton.setEnabled(false);
        ApiClient.getApiService().getBandDetails(bandId).enqueue(new Callback<BandDto>() {
            @Override
            public void onResponse(Call<BandDto> call, Response<BandDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BandDto band = response.body();
                    nameInputUpdate(band);
                    createBandButton.setEnabled(true);
                } else {
                    showMessage("Server error: " + response.code());
                    finish();
                }
            }

            @Override
            public void onFailure(Call<BandDto> call, Throwable t) {
                showMessage("Could not connect to server");
                finish();
            }
        });
    }

    private void nameInputUpdate(BandDto band) {

        bandNameInput.setText(band.getName());
        locationInput.setText(band.getLocation());

        selectedGenres.clear();
        selectedGenres.addAll(band.getGenresPlaying());

        updateGenreButtonText();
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
            showMessage("Enter band name");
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

        BandRequest request = new BandRequest(name, new ArrayList<>(selectedGenres), location);
        boolean creating = bandId == -1;
        Call<BandDto> call;

        if (creating) {
            call = ApiClient.getApiService().createBand(request);
        } else {
            call = ApiClient.getApiService().updateBand(bandId, request);
        }

        createBandButton.setEnabled(false);
        call.enqueue(new Callback<BandDto>() {
            @Override
            public void onResponse(Call<BandDto> call, Response<BandDto> response) {
                createBandButton.setEnabled(true);
                if (response.isSuccessful()) {
                    showMessage(creating ? "Band created" : "Band information updated");
                    finish();
                } else if (response.code() == 403) {
                    showMessage("You do not have permission");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BandDto> call, Throwable t) {
                createBandButton.setEnabled(true);
                showMessage("Could not connect to server");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}