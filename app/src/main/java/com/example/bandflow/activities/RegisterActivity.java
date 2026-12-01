package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private EditText usernameInput;
    private EditText nameInput;
    private EditText locationInput;
    private EditText passwordInput;
    private EditText confirmPasswordInput;
    private Button registerButton;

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
        registerButton = findViewById(R.id.registerButton);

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
            showMessage("Enter username");
            return;
        }

        if (name.isEmpty()) {
            showMessage("Enter name");
            return;
        }

        if (location.isEmpty()) {
            showMessage("Enter location");
            return;
        }

        if (password.length() < 8) {
            showMessage("Password must contain at least 8 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match");
            return;
        }

        RegisterRequest request = new RegisterRequest(username, name, location, password, confirmPassword);
        registerButton.setEnabled(false);

        ApiClient.getApiService().register(request).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response){
                        registerButton.setEnabled(true);
                        if (response.isSuccessful()) {
                            showMessage("Registration successful");
                            finish();
                        } else if (response.code() == 409) {
                            showMessage("Username already exists");
                        } else if (response.code() == 400) {
                            showMessage("Invalid registration data");
                        } else {
                            showMessage("Server error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        registerButton.setEnabled(true);
                        showMessage("Could not connect to server");
                    }
                });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}