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
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.data.seed.DemoDataSeeder;
import com.example.bandflow.model.User;
import com.example.bandflow.service.AuthService;
import com.example.bandflow.session.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        EditText usernameInput = findViewById(R.id.editTextTextUsername);
        EditText passwordInput = findViewById(R.id.editTextTextPassword);
        Button registerButton = findViewById(R.id.registerButton);
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
        Button loginButton = findViewById(R.id.loginButton);
        DemoDataSeeder.seedIfEmpty(this);
        BandFlowDatabase database = BandFlowDatabase.getInstance(this);
        AuthService authService = new AuthService(database.userDao());
        ExecutorService executor = Executors.newSingleThreadExecutor();

        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            executor.execute(() -> {
                User user = authService.login(username,password);

                runOnUiThread(() -> {
                    if(user != null){
                        SessionManager.login(user);
                        Toast.makeText(MainActivity.this, "Prisijungta kaip " + user.getName(), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this,HomeActivity.class);
                        startActivity(intent);
                        finish();
                    }
                    else{
                        Toast.makeText(MainActivity.this,"Neteisingas vartotojo vardas arba slaptazodis", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}