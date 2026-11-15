package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.data.database.BandFlowDatabase;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.BandMember;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.service.BandMembershipService;
import com.example.bandflow.session.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BandDetailsActivity extends AppCompatActivity {

    private BandFlowDatabase database;
    private ExecutorService executor;
    private BandMembershipService membershipService;

    private int bandId;

    private TextView bandNameText;
    private TextView bandGenresText;
    private TextView bandLocationText;

    private Button membersButton;
    private Button joinRequestsButton;
    private Button editBandButton;
    private Button deleteBandButton;
    private Button leaveBandButton;
    private Button createListingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_band_details);

        database = BandFlowDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();
        membershipService = new BandMembershipService(database);

        bandId = getIntent().getIntExtra("bandId", -1);

        if (bandId == -1) {
            finish();
            return;
        }

        ImageButton backButton = findViewById(R.id.backButton);

        bandNameText = findViewById(R.id.bandNameText);
        bandGenresText = findViewById(R.id.bandGenresText);
        bandLocationText = findViewById(R.id.bandLocationText);

        createListingButton = findViewById(R.id.createListingButton);
        membersButton = findViewById(R.id.membersButton);
        joinRequestsButton = findViewById(R.id.joinRequestsButton);
        editBandButton = findViewById(R.id.editBandButton);
        deleteBandButton = findViewById(R.id.deleteBandButton);
        leaveBandButton = findViewById(R.id.leaveBandButton);

        backButton.setOnClickListener(v -> finish());

        membersButton.setOnClickListener(v -> {
            Intent intent = new Intent(BandDetailsActivity.this, BandMembersActivity.class);
            intent.putExtra("bandId", bandId);
            startActivity(intent);
        });

        joinRequestsButton.setOnClickListener(v -> {
            Intent intent = new Intent(BandDetailsActivity.this, JoinRequestsActivity.class);
            intent.putExtra("bandId", bandId);
            startActivity(intent);
        });

        editBandButton.setOnClickListener(v -> {
            Intent intent = new Intent(BandDetailsActivity.this, CreateBandActivity.class);
            intent.putExtra("bandId", bandId);
            startActivity(intent);
        });

        leaveBandButton.setOnClickListener(v ->
                leaveBand()
        );

        deleteBandButton.setOnClickListener(v ->
                showDeleteConfirmation()
        );

        createListingButton.setOnClickListener(v -> {
            Intent intent = new Intent(BandDetailsActivity.this, CreateListingActivity.class);
            intent.putExtra("bandId", bandId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bandId != -1) {
            loadBandDetails();
        }
    }

    private void loadBandDetails() {
        executor.execute(() -> {
            Band band = database.bandDao().getBandById(bandId);
            if (band == null) {
                runOnUiThread(this::finish);
                return;
            }
            int currentUserId = SessionManager.getCurrentUserId();
            BandMember currentMembership = database.bandMemberDao().getMembership(currentUserId, bandId);
            boolean isAdmin = band.getCreatedByUserId() == currentUserId;
            if (!isAdmin && currentMembership != null && currentMembership.getRole() == BandRole.ADMIN) {
                isAdmin = true;
            }

            boolean isMember = currentMembership != null;
            boolean finalIsAdmin = isAdmin;
            runOnUiThread(() -> {
                bandNameText.setText(band.getName());
                String genres = band.getGenresPlaying().toString().replace("[", "").replace("]", "");
                bandGenresText.setText("Genres: " + genres);
                bandLocationText.setText("Location: " + band.getLocation());
                if (finalIsAdmin) {
                    joinRequestsButton.setVisibility(View.VISIBLE);
                    createListingButton.setVisibility(View.VISIBLE);
                    editBandButton.setVisibility(View.VISIBLE);
                    deleteBandButton.setVisibility(View.VISIBLE);
                } else {
                    joinRequestsButton.setVisibility(View.GONE);
                    createListingButton.setVisibility(View.GONE);
                    editBandButton.setVisibility(View.GONE);
                    deleteBandButton.setVisibility(View.GONE);
                }
                if (!finalIsAdmin && isMember) {
                    leaveBandButton.setVisibility(View.VISIBLE);
                } else {
                    leaveBandButton.setVisibility(View.GONE);
                }
            });
        });
    }

    private void leaveBand() {
        executor.execute(() -> {
            boolean left = membershipService.leaveBand(SessionManager.getCurrentUserId(), bandId);
            runOnUiThread(() -> {
                if (left) {
                    Toast.makeText(BandDetailsActivity.this, "You left the band", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(BandDetailsActivity.this, "Cannot leave band", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this).setTitle("Delete band").setMessage("Are you sure you want to delete this band?").setPositiveButton("Delete", (dialog, which) -> deleteBand()).setNegativeButton("Cancel", null).show();
    }

    private void deleteBand() {
        executor.execute(() -> {
            boolean deleted = membershipService.deleteBand(SessionManager.getCurrentUserId(), bandId);
            runOnUiThread(() -> {
                if (deleted) {
                    Toast.makeText(BandDetailsActivity.this, "Band deleted", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(BandDetailsActivity.this, "Cannot delete band", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}