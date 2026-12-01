package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.MyBandsAdapter;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandDto;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.MyBandItem;
import com.example.bandflow.session.SessionManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyBandsActivity extends AppCompatActivity {
    private MyBandsAdapter myBandsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.isLoggedIn()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_my_bands);
        RecyclerView myBandsRecyclerView = findViewById(R.id.myBandsRecyclerView);

        myBandsAdapter = new MyBandsAdapter();
        myBandsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        myBandsRecyclerView.setAdapter(myBandsAdapter);

        myBandsAdapter.setOnBandClickListener(bandId -> {
            Intent intent = new Intent(MyBandsActivity.this, BandDetailsActivity.class);
            intent.putExtra("bandId", bandId);
            startActivity(intent);
        });

        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        Button createBandButton = findViewById(R.id.createBandButton);
        createBandButton.setOnClickListener(v -> {
            Intent intent = new Intent(MyBandsActivity.this, CreateBandActivity.class);
            startActivity(intent);
        });
    }

    private void loadMyBands() {
        ApiClient.getApiService().getMyBands().enqueue(new Callback<List<BandDto>>() {
            @Override
            public void onResponse(Call<List<BandDto>> call, Response<List<BandDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MyBandItem> items = new ArrayList<>();
                    for (BandDto dto : response.body()) {
                        Band band = new Band();
                        band.setId(dto.getId());
                        band.setName(dto.getName());
                        band.setLocation(dto.getLocation());
                        band.setGenresPlaying(dto.getGenresPlaying());
                        band.setCreatedByUserId(dto.getCreatedByUserId());
                        if (dto.getCreationDate() != null) {
                            band.setCreationDate(LocalDate.parse(dto.getCreationDate()));
                        }
                        items.add(new MyBandItem(band, dto.getRole()));
                    }
                    myBandsAdapter.setData(items);
                } else {
                    Toast.makeText(MyBandsActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<BandDto>> call, Throwable t) {
                Toast.makeText(MyBandsActivity.this, "Could not connect to server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyBands();
    }
}