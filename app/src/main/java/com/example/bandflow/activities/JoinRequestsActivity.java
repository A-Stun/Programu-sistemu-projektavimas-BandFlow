package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.JoinRequestsAdapter;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.JoinRequest;
import com.example.bandflow.model.JoinRequestItem;
import com.example.bandflow.model.JoinRequestStatus;
import com.example.bandflow.model.User;
import com.example.bandflow.model.UserInstrument;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JoinRequestsActivity extends AppCompatActivity {
    private BandFlowDatabase database;
    private ExecutorService executor;
    private JoinRequestsAdapter adapter;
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
        adapter.setOnRequestActionListener(
                new JoinRequestsAdapter.OnRequestActionListener() {
                    @Override
                    public void onAccept(JoinRequestItem item) {
                        acceptRequest(item);
                    }

                    @Override
                    public void onReject(JoinRequestItem item) {
                        rejectRequest(item);
                    }
                }
        );
        joinRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        joinRequestsRecyclerView.setAdapter(adapter);
        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();
        loadRequests(bandId);
    }

    private void loadRequests(int bandId) {
        executor.execute(() -> {
            List<JoinRequest> requests = database.joinRequestDao().getRequestsByBandAndStatus(bandId, JoinRequestStatus.PENDING);
            List<JoinRequestItem> items = new ArrayList<>();
            for (JoinRequest request : requests) {
                User user = database.userDao().getUserById(request.getUserId());
                if (user == null) {
                    continue;
                }
                List<UserInstrument> instruments = database.userInstrumentDao().getInstrumentsByUserId(user.getId());
                items.add(new JoinRequestItem(request, user, instruments));
            }
            runOnUiThread(() ->
                    adapter.setData(items)
            );
        });
    }

    private void acceptRequest(JoinRequestItem item) {
        executor.execute(() -> {
            JoinRequest request = item.getJoinRequest();
            BandMember existingMember = database.bandMemberDao().getMembership(request.getUserId(), request.getBandId());
            if (existingMember == null) {
                BandMember member = new BandMember();
                member.setUserId(request.getUserId());
                member.setBandId(request.getBandId());
                member.setRole(BandRole.MEMBER);
                database.bandMemberDao().insert(member);
            }
            request.setStatus(JoinRequestStatus.ACCEPTED);
            database.joinRequestDao().update(request);
            runOnUiThread(() -> {
                Toast.makeText(JoinRequestsActivity.this, "Request accepted", Toast.LENGTH_SHORT).show();
                loadRequests(request.getBandId());
            });
        });
    }

    private void rejectRequest(JoinRequestItem item) {
        executor.execute(() -> {
            JoinRequest request = item.getJoinRequest();
            request.setStatus(JoinRequestStatus.REJECTED);
            database.joinRequestDao().update(request);
            runOnUiThread(() -> {
                Toast.makeText(JoinRequestsActivity.this, "Request rejected", Toast.LENGTH_SHORT).show();
                loadRequests(request.getBandId());
            });
        });
    }
}