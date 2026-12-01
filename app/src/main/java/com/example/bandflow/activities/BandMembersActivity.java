package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.BandMembersAdapter;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandMemberDto;
import com.example.bandflow.api.dto.UserInstrumentDto;
import com.example.bandflow.model.BandMemberItem;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.User;
import com.example.bandflow.model.UserInstrument;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BandMembersActivity extends AppCompatActivity {

    private BandMembersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_band_members);
        int bandId = getIntent().getIntExtra("bandId", -1);
        if (bandId == -1) {
            finish();
            return;
        }

        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
        RecyclerView membersRecyclerView = findViewById(R.id.membersRecyclerView);

        adapter = new BandMembersAdapter();
        membersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        membersRecyclerView.setAdapter(adapter);
        adapter.setOnRemoveMemberClickListener(item -> removeMember(bandId, item));
        loadMembers(bandId);
    }

    private void loadMembers(int bandId) {
        ApiClient.getApiService().getBandMembers(bandId).enqueue(new Callback<List<BandMemberDto>>() {
            @Override
            public void onResponse(Call<List<BandMemberDto>> call, Response<List<BandMemberDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<BandMemberItem> items = new ArrayList<>();
                    boolean currentUserIsAdmin = false;
                    for (BandMemberDto dto : response.body()) {
                        User user = new User();
                        user.setId(dto.getUserId());
                        user.setUsername(dto.getUsername());
                        user.setName(dto.getName());
                        List<UserInstrument> instruments = new ArrayList<>();
                        for (UserInstrumentDto instrumentDto : dto.getInstruments()) {
                            UserInstrument instrument = new UserInstrument();
                            instrument.setUserId(dto.getUserId());
                            instrument.setInstrument(instrumentDto.getInstrument());
                            instrument.setExperienceLevel(instrumentDto.getExperienceLevel());
                            instruments.add(instrument);
                        }

                        items.add(new BandMemberItem(user, dto.getRole(), instruments));
                        if (dto.getUserId() == SessionManager.getCurrentUserId()) {
                            currentUserIsAdmin = dto.getRole() == BandRole.ADMIN;
                        }
                    }
                    adapter.setData(items, currentUserIsAdmin);
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<BandMemberDto>> call, Throwable t) {
                showMessage("Could not connect to server");
            }
        });
    }

    private void removeMember(int bandId, BandMemberItem item) {
        int memberUserId = item.getUser().getId();
        ApiClient.getApiService().removeMember(bandId, memberUserId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showMessage("Member removed");
                    loadMembers(bandId);
                } else if (response.code() == 403) {
                    showMessage("Cannot remove member");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showMessage("Could not connect to server");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}