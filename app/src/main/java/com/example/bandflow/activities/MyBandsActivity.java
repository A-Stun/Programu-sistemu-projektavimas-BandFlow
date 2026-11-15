package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.MyBandsAdapter;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.MyBandItem;
import com.example.bandflow.session.SessionManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyBandsActivity extends AppCompatActivity {

    private MyBandsAdapter myBandsAdapter;
    private BandFlowDatabase database;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(!SessionManager.isLoggedIn()){
            finish();
            return;
        }
        setContentView(R.layout.activity_my_bands);

        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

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
        executor.execute(() -> {
            int currentUserId = SessionManager.getCurrentUserId();
            List<MyBandItem> items = new ArrayList<>();
            Set<Integer> addedBandIds = new HashSet<>();

            List<Band> createdBands = database.bandDao().getBandsCreatedByUser(currentUserId);
            for (Band band : createdBands) {
                items.add(new MyBandItem(band, BandRole.ADMIN));
                addedBandIds.add(band.getId());
            }

            List<BandMember> memberships = database.bandMemberDao().getMembershipsByUserId(currentUserId);
            for (BandMember membership : memberships) {
                if (!addedBandIds.contains(membership.getBandId())) {
                    Band band = database.bandDao().getBandById(membership.getBandId());
                    if (band != null) {
                        items.add(new MyBandItem(band, membership.getRole()));
                        addedBandIds.add(band.getId());
                    }
                }
            }

            runOnUiThread(() ->
                    myBandsAdapter.setData(items)
            );
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyBands();
    }
}
