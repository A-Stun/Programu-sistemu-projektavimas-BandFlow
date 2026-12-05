package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.ProfileInstrumentAdapter;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.ProfileDto;
import com.example.bandflow.api.dto.ProfileRequest;
import com.example.bandflow.api.dto.UserInstrumentDto;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.UserInstrument;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    private RecyclerView instrumentsRecyclerView;
    private ProfileInstrumentAdapter instrumentAdapter;

    private Button addInstrumentButton;
    private EditText nameInput;
    private EditText locationInput;
    private EditText descriptionInput;
    private SwitchCompat lookingForBandSwitch;
    private Button genreButton;
    private EditText currentPasswordInput;
    private EditText newPasswordInput;
    private EditText confirmPasswordInput;


    private Button saveProfileButton;
    private final List<Genre> selectedGenres = new ArrayList<>();
    private final List<UserInstrument> editedInstruments = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        instrumentsRecyclerView = findViewById(R.id.instrumentsRecyclerView);
        nameInput = findViewById(R.id.nameInput);
        locationInput = findViewById(R.id.locationInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        lookingForBandSwitch = findViewById(R.id.lookingForBandSwitch);
        genreButton = findViewById(R.id.genreButton);
        addInstrumentButton = findViewById(R.id.addInstrumentButton);
        ImageButton backButton = findViewById(R.id.backButton);
        currentPasswordInput = findViewById(R.id.currentPasswordInput);
        newPasswordInput = findViewById(R.id.newPasswordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        saveProfileButton = findViewById(R.id.saveProfileButton);

        instrumentAdapter = new ProfileInstrumentAdapter();

        instrumentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        instrumentsRecyclerView.setAdapter(instrumentAdapter);


        genreButton.setOnClickListener(v -> showGenreDialog());
        saveProfileButton.setOnClickListener(v -> saveProfile());
        instrumentAdapter.setOnRemoveClickListener(userInstrument -> {
            editedInstruments.remove(userInstrument);
            instrumentAdapter.setData(editedInstruments);
        });
        addInstrumentButton.setOnClickListener(v -> showAddInstrumentDialog());
        backButton.setOnClickListener(v -> finish());
        loadProfile();
    }

    private void loadProfile() {
        saveProfileButton.setEnabled(false);
        ApiClient.getApiService().getProfile().enqueue(new Callback<ProfileDto>() {
            @Override
            public void onResponse(Call<ProfileDto> call, Response<ProfileDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    applyProfile(response.body());
                    saveProfileButton.setEnabled(true);
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ProfileDto> call, Throwable t) {
                showMessage("Could not connect to server");
            }
        });
    }


    private void updateGenreButtonText() {
        if (selectedGenres.isEmpty()) {
            genreButton.setText("Select favourite genres");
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

    private void showAddInstrumentDialog() {
            Instrument[] instruments = Instrument.values();
            String[] instrumentNames = new String[instruments.length];
            for (int i = 0; i < instruments.length; i++) {
                instrumentNames[i] = instruments[i].name();
            }
            new AlertDialog.Builder(this).setTitle("Select instrument").setItems(instrumentNames, (dialog, which) -> {
                                Instrument selectedInstrument = instruments[which];
                                showExperienceDialogForInstrument(selectedInstrument);
                            }).show();
    }

    private void showExperienceDialogForInstrument(Instrument instrument) {
        ExperienceLevel[] levels = ExperienceLevel.values();
        String[] levelNames = new String[levels.length];
        for (int i = 0; i < levels.length; i++) {
            levelNames[i] = levels[i].name();
        }
        new AlertDialog.Builder(this).setTitle("Select experience for " + instrument.name()).setItems(levelNames, (dialog, which) -> {
                            ExperienceLevel selectedExperience = levels[which];
                            addInstrument(instrument, selectedExperience);
                        }).show();
    }


    private void addInstrument(Instrument instrument, ExperienceLevel experienceLevel) {
        for (UserInstrument existing : editedInstruments) {
            if (existing.getInstrument() == instrument) {
                Toast.makeText(this, "Instrument already added", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        UserInstrument userInstrument = new UserInstrument();
        userInstrument.setUserId(SessionManager.getCurrentUserId());
        userInstrument.setInstrument(instrument);
        userInstrument.setExperienceLevel(experienceLevel);
        editedInstruments.add(userInstrument);
        instrumentAdapter.setData(editedInstruments);
    }

    private void saveProfile() {
        String name = nameInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        boolean lookingForBand = lookingForBandSwitch.isChecked();
        String currentPassword = currentPasswordInput.getText().toString();
        String newPassword = newPasswordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();

        if (name.isEmpty()) {
            showMessage("Enter name");
            return;
        }

        if (location.isEmpty()) {
            showMessage("Enter location");
            return;
        }

        boolean wantsToChangePassword = !currentPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty();
        if (wantsToChangePassword) {
            if (currentPassword.isEmpty()) {
                showMessage("Enter current password");
                return;
            }

            if (newPassword.length() < 8) {
                showMessage("Password must contain at least 8 characters");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                showMessage("Passwords do not match");
                return;
            }
        }

        List<UserInstrumentDto> instruments = new ArrayList<>();
        for (UserInstrument instrument : editedInstruments) {
            instruments.add(new UserInstrumentDto(instrument.getInstrument(), instrument.getExperienceLevel()));
        }

        ProfileRequest request = new ProfileRequest(name, location, new ArrayList<>(selectedGenres), instruments, currentPassword, newPassword, confirmPassword, description, lookingForBand);
        saveProfileButton.setEnabled(false);

        ApiClient.getApiService().updateProfile(request).enqueue(new Callback<ProfileDto>() {
            @Override
            public void onResponse(Call<ProfileDto> call, Response<ProfileDto> response) {
                saveProfileButton.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    applyProfile(response.body());
                    currentPasswordInput.setText("");
                    newPasswordInput.setText("");
                    confirmPasswordInput.setText("");
                    showMessage("Profile saved");
                } else if (response.code() == 400) {
                    showMessage("Invalid profile data or password");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ProfileDto> call, Throwable t) {
                saveProfileButton.setEnabled(true);
                showMessage("Could not connect to server");
            }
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

        new AlertDialog.Builder(this).setTitle("Select favourite genres").setMultiChoiceItems(genreNames, checkedItems, (dialog, which, isChecked) -> {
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

    private void applyProfile(ProfileDto profile) {
        nameInput.setText(profile.getName());
        locationInput.setText(profile.getLocation());
        descriptionInput.setText(profile.getDescription());
        lookingForBandSwitch.setChecked(profile.isLookingForBand());
        selectedGenres.clear();
        selectedGenres.addAll(profile.getFavouriteGenres());

        updateGenreButtonText();
        editedInstruments.clear();
        for (UserInstrumentDto dto : profile.getInstruments()) {
            UserInstrument instrument = new UserInstrument();
            instrument.setUserId(profile.getUserId());
            instrument.setInstrument(dto.getInstrument());
            instrument.setExperienceLevel(dto.getExperienceLevel());
            editedInstruments.add(instrument);
        }
        instrumentAdapter.setData(editedInstruments);
        if (SessionManager.getCurrentUser() != null){
            SessionManager.getCurrentUser().setName(profile.getName());
            SessionManager.getCurrentUser().setLocation(profile.getLocation());
            SessionManager.getCurrentUser().setFavouriteGenres(new ArrayList<>(selectedGenres));
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}