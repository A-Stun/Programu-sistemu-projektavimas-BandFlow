package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.ProfileInstrumentAdapter;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.User;
import com.example.bandflow.model.UserInstrument;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {
    private RecyclerView instrumentsRecyclerView;
    private ProfileInstrumentAdapter instrumentAdapter;

    private Button addInstrumentButton;
    private EditText nameInput;
    private EditText locationInput;
    private Button genreButton;
    private EditText currentPasswordInput;
    private EditText newPasswordInput;
    private EditText confirmPasswordInput;

    private Button saveProfileButton;
    private final List<Genre> selectedGenres = new ArrayList<>();
    private final List<UserInstrument> editedInstruments = new ArrayList<>();

    private BandFlowDatabase database;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        instrumentsRecyclerView = findViewById(R.id.instrumentsRecyclerView);
        nameInput = findViewById(R.id.nameInput);
        locationInput = findViewById(R.id.locationInput);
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
        loadInstruments();
        loadProfile();
        loadInstruments();
    }


    private void loadInstruments() {
        executor.execute(() -> {
            int currentUserId = SessionManager.getCurrentUserId();
            List<UserInstrument> instruments = database.userInstrumentDao().getInstrumentsByUserId(currentUserId);
            runOnUiThread(() -> {
                editedInstruments.clear();
                editedInstruments.addAll(instruments);
                instrumentAdapter.setData(editedInstruments);
            });
        });
    }

    private void loadProfile() {
        executor.execute(() -> {
            int currentUserId = SessionManager.getCurrentUserId();
            User user = database.userDao().getUserById(currentUserId);
            if (user == null) {
                return;
            }
            runOnUiThread(() -> {
                nameInput.setText(user.getName());
                locationInput.setText(user.getLocation());
                selectedGenres.clear();
                if (user.getFavouriteGenres() != null) {
                    selectedGenres.addAll(user.getFavouriteGenres());
                }
                updateGenreButtonText();
            });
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
        String currentPassword = currentPasswordInput.getText().toString();
        String newPassword = newPasswordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();
        if (name.isEmpty()) {
            Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (location.isEmpty()) {
            Toast.makeText(this, "Enter location", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            int currentUserId = SessionManager.getCurrentUserId();
            User user = database.userDao().getUserById(currentUserId);
            if (user == null) {
                return;
            }
            boolean wantsToChangePassword = !currentPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty();
            if (wantsToChangePassword) {
                if (!user.getPassword().equals(currentPassword)) {
                    runOnUiThread(() ->
                            Toast.makeText(ProfileActivity.this, "Current password is incorrect", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }
                if (newPassword.isEmpty()) {
                    runOnUiThread(() ->
                            Toast.makeText(ProfileActivity.this, "Enter new password", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    runOnUiThread(() ->
                            Toast.makeText(ProfileActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    );
                    return;
                }
                user.setPassword(newPassword);
            }

            user.setName(name);
            user.setLocation(location);
            user.setFavouriteGenres(new ArrayList<>(selectedGenres));
            database.userDao().update(user);

            database.userInstrumentDao().deleteInstrumentsByUserId(currentUserId);
            for (UserInstrument edited : editedInstruments) {
                UserInstrument instrument = new UserInstrument();
                instrument.setUserId(currentUserId);
                instrument.setInstrument(edited.getInstrument());
                instrument.setExperienceLevel(edited.getExperienceLevel());
                database.userInstrumentDao().insert(instrument);}
            runOnUiThread(() -> {
                Toast.makeText(ProfileActivity.this, "Profile saved", Toast.LENGTH_SHORT).show();
                currentPasswordInput.setText("");
                newPasswordInput.setText("");
                confirmPasswordInput.setText("");
                loadInstruments();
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
}