package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.session.SessionManager;

public class HomeActivity  extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        TextView welcomeText = findViewById(R.id.welcomeText);
        Button searchBandButton = findViewById(R.id.searchBandButton);
        Button profileButton = findViewById(R.id.profileButton);

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
        searchBandButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,SearchBandActivity.class);
            startActivity(intent);
        });

        Button myBandsButton = findViewById(R.id.myBandsButton);

        myBandsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,MyBandsActivity.class);
            startActivity(intent);
        });

        Button logoutButton = findViewById(R.id.logoutButton);

        logoutButton.setOnClickListener(v -> {
            SessionManager.logout();
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        if(SessionManager.isLoggedIn()){
            welcomeText.setText("Sveikas, " + SessionManager.getCurrentUser().getName() + "!");

        }
    }
}
