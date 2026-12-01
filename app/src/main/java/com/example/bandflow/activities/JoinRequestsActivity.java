package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.JoinRequestsAdapter;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.JoinRequestDto;
import com.example.bandflow.api.dto.UserInstrumentDto;
import com.example.bandflow.model.JoinRequest;
import com.example.bandflow.model.JoinRequestItem;
import com.example.bandflow.model.User;
import com.example.bandflow.model.UserInstrument;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class JoinRequestsActivity extends AppCompatActivity {
    private JoinRequestsAdapter adapter;
    private boolean actionInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_requests);

        int bandId = getIntent().getIntExtra("bandId", -1);

        if (bandId == -1) {
            finish();
            return;
        }

        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
        RecyclerView joinRequestsRecyclerView = findViewById(R.id.joinRequestsRecyclerView);

        adapter = new JoinRequestsAdapter();
        adapter.setOnRequestActionListener(new JoinRequestsAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(JoinRequestItem item) {
                acceptRequest(item);
            }
            @Override
            public void onReject(JoinRequestItem item) {
                rejectRequest(item);
            }
        });

        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        joinRequestsRecyclerView.setAdapter(adapter);
        loadRequests(bandId);
    }

    private void loadRequests(int bandId) {
        ApiClient.getApiService().getJoinRequests(bandId).enqueue(new Callback<List<JoinRequestDto>>() {
            @Override
            public void onResponse(Call<List<JoinRequestDto>> call, Response<List<JoinRequestDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<JoinRequestItem> items = new ArrayList<>();
                    for (JoinRequestDto dto : response.body()) {
                        JoinRequest request = new JoinRequest();

                        request.setId(dto.getId());
                        request.setUserId(dto.getUserId());
                        request.setBandId(dto.getBandId());
                        request.setListingId(dto.getListingId());
                        request.setStatus(dto.getStatus());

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

                        items.add(new JoinRequestItem(request, user, instruments));
                    }
                    adapter.setData(items);
                } else {
                    showMessage("Server error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<JoinRequestDto>> call, Throwable t) {
                showMessage("Could not connect to server");
            }
        });
    }

    private void acceptRequest(JoinRequestItem item) {
        JoinRequest request = item.getJoinRequest();
        executeRequestAction(ApiClient.getApiService().acceptRequest(request.getBandId(), request.getId()), request.getBandId(), "Request accepted");
    }

    private void rejectRequest(JoinRequestItem item) {
        JoinRequest request = item.getJoinRequest();
        executeRequestAction(ApiClient.getApiService().rejectRequest(request.getBandId(), request.getId()), request.getBandId(), "Request rejected");
    }

    private void executeRequestAction(Call<Void> call, int bandId, String successMessage) {
        if (actionInProgress) {
            return;
        }
        actionInProgress = true;
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                actionInProgress = false;
                if (response.isSuccessful()) {
                    showMessage(successMessage);
                    loadRequests(bandId);
                } else if (response.code() == 409) {
                    showMessage("Request already processed");
                    loadRequests(bandId);
                } else if (response.code() == 403) {
                    showMessage("You do not have permission");
                } else {
                    showMessage("Server error: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                actionInProgress = false;
                showMessage("Could not connect to server");
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}