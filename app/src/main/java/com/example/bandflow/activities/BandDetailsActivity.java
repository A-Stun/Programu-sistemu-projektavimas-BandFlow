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
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandDto;
import com.example.bandflow.model.BandRole;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BandDetailsActivity extends AppCompatActivity {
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
        setButtonsEnabled(false);
        ApiClient.getApiService().getBandDetails(bandId).enqueue(new Callback<BandDto>() {
            @Override
            public void onResponse(Call<BandDto> call, Response<BandDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BandDto band = response.body();

                    bandNameText.setText(band.getName());
                    String genres = band.getGenresPlaying().toString().replace("[", "").replace("]", "");
                    bandGenresText.setText("Genres: " + genres);
                    bandLocationText.setText("Location: " + band.getLocation());

                    boolean isAdmin = band.getRole() == BandRole.ADMIN;
                    boolean isCreator = band.isCreator();
                    joinRequestsButton.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                    createListingButton.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                    editBandButton.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                    deleteBandButton.setVisibility(isCreator ? View.VISIBLE : View.GONE);
                    leaveBandButton.setVisibility(!isCreator ? View.VISIBLE : View.GONE);
                    setButtonsEnabled(true);
                } else {
                    showMessage("Server error: " + response.code());
                    finish();
                }
            }

            @Override
            public void onFailure(Call<BandDto> call, Throwable t) {
                showMessage("Could not connect to server");
                finish();
            }
        });
    }

    private void leaveBand() {
        executeBandAction(ApiClient.getApiService().leaveBand(bandId), "You left the band");
    }
    private void deleteBand() {
        executeBandAction(ApiClient.getApiService().deleteBand(bandId), "Band deleted");
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this).setTitle("Delete band").setMessage("Are you sure you want to delete this band?").setPositiveButton("Delete", (dialog, which) -> deleteBand()).setNegativeButton("Cancel", null).show();
    }

    private void executeBandAction(Call<Void> call, String successMessage) {
        setButtonsEnabled(false);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showMessage(successMessage);
                    finish();
                } else {
                    setButtonsEnabled(true);
                    if (response.code() == 403) {
                        showMessage("You do not have permission");
                    } else {
                        showMessage("Server error: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                setButtonsEnabled(true);
                showMessage("Could not connect to server");
            }
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        membersButton.setEnabled(enabled);
        joinRequestsButton.setEnabled(enabled);
        editBandButton.setEnabled(enabled);
        deleteBandButton.setEnabled(enabled);
        leaveBandButton.setEnabled(enabled);
        createListingButton.setEnabled(enabled);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}