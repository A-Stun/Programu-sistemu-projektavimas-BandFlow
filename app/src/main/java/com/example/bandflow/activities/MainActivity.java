package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.bandflow.R;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.LoginRequest;
import com.example.bandflow.api.dto.LoginResponse;
import com.example.bandflow.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);
        EditText usernameInput = findViewById(R.id.editTextTextUsername);
        EditText passwordInput = findViewById(R.id.editTextTextPassword);
        Button registerButton = findViewById(R.id.registerButton);
        Button loginButton = findViewById(R.id.loginButton);

        registerButton.setOnClickListener(v -> {Intent intent = new Intent(MainActivity.this, RegisterActivity.class);startActivity(intent);});
        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Enter username and password", Toast.LENGTH_SHORT).show();return;
            }
            loginButton.setEnabled(false);
            LoginRequest request = new LoginRequest(username, password);
            ApiClient.getApiService().login(request).enqueue(new Callback<LoginResponse>() {
                        @Override
                        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                            loginButton.setEnabled(true);
                            if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                                LoginResponse user = response.body();
                                SessionManager.login(user);
                                Toast.makeText(MainActivity.this, "Prisijungta kaip " + user.getName(), Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish();
                            } else if (response.code() == 401) {
                                Toast.makeText(MainActivity.this, "Neteisingas vartotojo vardas arba slaptažodis", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(MainActivity.this, "Serverio klaida: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<LoginResponse> call, Throwable t) {
                            loginButton.setEnabled(true);
                            Toast.makeText(MainActivity.this, "Nepavyko prisijungti prie serverio", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
        });
    }
}