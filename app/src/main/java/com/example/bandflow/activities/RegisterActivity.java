package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.User;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {
    private EditText usernameInput;
    private EditText nameInput;
    private EditText locationInput;
    private EditText passwordInput;
    private EditText confirmPasswordInput;

    private BandFlowDatabase database;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        ImageButton backButton = findViewById(R.id.backButton);
        usernameInput = findViewById(R.id.usernameInput);
        nameInput = findViewById(R.id.nameInput);
        locationInput = findViewById(R.id.locationInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        Button registerButton = findViewById(R.id.registerButton);

        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        backButton.setOnClickListener(v -> finish());
        registerButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = usernameInput.getText().toString().trim();
        String name = nameInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();

        if (username.isEmpty()) {
            Toast.makeText(this, "Enter username", Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.isEmpty()) {
            Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (location.isEmpty()) {
            Toast.makeText(this, "Enter location", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Enter password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            User existingUser = database.userDao().getUserByUsername(username);
            if (existingUser != null) {
                runOnUiThread(() ->
                        Toast.makeText(RegisterActivity.this, "Username already exists", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setName(name);
            user.setLocation(location);
            user.setPassword(password);
            user.setFavouriteGenres(new ArrayList<>());

            database.userDao().insert(user);
            runOnUiThread(() -> {
                Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}