package com.example.bandflow.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.BandMembersAdapter;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.BandMemberItem;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.User;
import com.example.bandflow.model.UserInstrument;
import com.example.bandflow.service.BandMembershipService;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BandMembersActivity extends AppCompatActivity {
    private BandFlowDatabase database;
    private ExecutorService executor;
    private BandMembersAdapter adapter;
    private BandMembershipService membershipService;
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
        database = BandFlowDatabase.getInstance(this);
        membershipService = new BandMembershipService(database);
        adapter.setOnRemoveMemberClickListener(item -> removeMember(bandId,item));
        executor = Executors.newSingleThreadExecutor();
        loadMembers(bandId);
    }

    private void removeMember(int bandId, BandMemberItem item) {
        executor.execute(() -> {
            boolean removed = membershipService.removeMember(SessionManager.getCurrentUserId(),bandId,item.getUser().getId());
            runOnUiThread(() -> {
                if(removed){
                    Toast.makeText(BandMembersActivity.this, "Member removed", Toast.LENGTH_SHORT).show();
                    loadMembers(bandId);
                }
                else{
                    Toast.makeText(BandMembersActivity.this, "Cannot remove member", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void loadMembers(int bandId) {
        executor.execute(() -> {
            List<BandMemberItem> items = new ArrayList<>();
            Band band = database.bandDao().getBandById(bandId);
            if (band == null) {
                return;
            }
            User creator = database.userDao().getUserById(band.getCreatedByUserId());
            if (creator != null) {
                List<UserInstrument> creatorInstruments = database.userInstrumentDao().getInstrumentsByUserId(creator.getId());
                items.add(new BandMemberItem(creator, BandRole.ADMIN, creatorInstruments));
            }

            List<BandMember> members = database.bandMemberDao().getMembersByBandId(bandId);
            for (BandMember member : members) {
                if (member.getUserId() == band.getCreatedByUserId()) {
                    continue;
                }
                User user = database.userDao().getUserById(member.getUserId());
                if (user == null) {
                    continue;
                }
                List<UserInstrument> instruments = database.userInstrumentDao().getInstrumentsByUserId(user.getId());
                items.add(new BandMemberItem(user, member.getRole(), instruments));
            }

            int currentUserId = SessionManager.getCurrentUserId();
            boolean currentUserIsAdmin = band.getCreatedByUserId() == currentUserId;
            if (!currentUserIsAdmin) {
                BandMember membership = database.bandMemberDao().getMembership(currentUserId, bandId);
                currentUserIsAdmin = membership != null && membership.getRole() == BandRole.ADMIN;
            }
            boolean finalCurrentUserIsAdmin = currentUserIsAdmin;
            runOnUiThread(() ->
                    adapter.setData(items, finalCurrentUserIsAdmin)
            );
        });
    }
}