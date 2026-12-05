package com.example.bandflow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandflow.R;
import com.example.bandflow.session.SessionManager;

import android.view.View;

import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandInvitationDto;
import com.example.bandflow.model.InvitationStatus;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity  extends AppCompatActivity {
    private TextView notificationCountText;
    private Call<List<BandInvitationDto>> invitationsCall;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_home);

        TextView welcomeText = findViewById(R.id.welcomeText);
        Button searchBandButton = findViewById(R.id.searchBandButton);
        Button profileButton = findViewById(R.id.profileButton);
        Button searchMusiciansButton = findViewById(R.id.searchMusiciansButton);
        Button myBandsButton = findViewById(R.id.myBandsButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        ImageButton notificationsButton = findViewById(R.id.notificationsButton);
        notificationCountText = findViewById(R.id.notificationCountText);

        notificationsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, NotificationsActivity.class);
            startActivity(intent);
        });

        searchMusiciansButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_SEARCH_TYPE, SearchActivity.MUSICIANS);
            startActivity(intent);
        });

        searchBandButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra(SearchActivity.EXTRA_SEARCH_TYPE, SearchActivity.BANDS);
            startActivity(intent);
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        myBandsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,MyBandsActivity.class);
            startActivity(intent);
        });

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

    private void loadNotificationCount() {
        if (invitationsCall != null) {
            invitationsCall.cancel();
        }

        invitationsCall = ApiClient.getApiService().getMyInvitations();
        invitationsCall.enqueue(new Callback<List<BandInvitationDto>>() {
            @Override
            public void onResponse(Call<List<BandInvitationDto>> call, Response<List<BandInvitationDto>> response) {
                if (call != invitationsCall || call.isCanceled() || isFinishing() || isDestroyed()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    int count = 0;
                    for (BandInvitationDto invitation : response.body()) {
                        if (invitation.getStatus() == InvitationStatus.PENDING) {
                            count++;
                        }
                    }

                    if (count > 0) {
                        notificationCountText.setText(count > 99 ? "99+" : String.valueOf(count));
                        notificationCountText.setVisibility(View.VISIBLE);
                    } else {
                        notificationCountText.setVisibility(View.GONE);
                    }
                } else {
                    notificationCountText.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<BandInvitationDto>> call, Throwable t) {
                if (call != invitationsCall || call.isCanceled() || isFinishing() || isDestroyed()) {
                    return;
                }
                notificationCountText.setVisibility(View.GONE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.isLoggedIn()) {
            loadNotificationCount();
        }
    }

    @Override
    protected void onDestroy() {
        if (invitationsCall != null) {
            invitationsCall.cancel();
        }
        super.onDestroy();
    }
}
