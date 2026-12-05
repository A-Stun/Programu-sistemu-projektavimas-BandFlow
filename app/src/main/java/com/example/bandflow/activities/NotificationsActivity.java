package com.example.bandflow.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.adapter.InvitationAdapter;
import com.example.bandflow.api.ApiClient;
import com.example.bandflow.api.dto.BandInvitationDto;
import com.example.bandflow.session.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {
    private InvitationAdapter invitationAdapter;
    private TextView emptyNotificationsText;
    private Call<List<BandInvitationDto>> invitationsCall;
    private boolean actionInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.isLoggedIn()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_notifications);
        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        emptyNotificationsText = findViewById(R.id.emptyNotificationsText);
        RecyclerView recyclerView = findViewById(R.id.notificationsRecyclerView);

        invitationAdapter = new InvitationAdapter();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        recyclerView.setAdapter(invitationAdapter);

        invitationAdapter.setOnInvitationActionListener(new InvitationAdapter.OnInvitationActionListener() {
                    @Override
                    public void onAccept(BandInvitationDto invitation) {
                        confirmAction(invitation, true);
                    }

                    @Override
                    public void onReject(BandInvitationDto invitation) {
                        confirmAction(invitation, false);
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (invitationAdapter != null && !actionInProgress) {
            loadInvitations();
        }
    }

    private void loadInvitations() {

        if (invitationsCall != null) {
            invitationsCall.cancel();
        }

        invitationAdapter.setActionsEnabled(false);
        invitationsCall = ApiClient.getApiService().getMyInvitations();
        invitationsCall.enqueue(new Callback<List<BandInvitationDto>>() {
                    @Override
                    public void onResponse(Call<List<BandInvitationDto>> call, Response<List<BandInvitationDto>> response) {
                        if (call != invitationsCall || call.isCanceled() || isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (response.isSuccessful() && response.body() != null) {
                            invitationAdapter.setData(response.body());
                            invitationAdapter.setActionsEnabled(true);
                            emptyNotificationsText.setText("No notifications yet");
                            emptyNotificationsText.setVisibility(response.body().isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            showMessage("Server error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<BandInvitationDto>> call, Throwable t) {
                        if (call != invitationsCall || call.isCanceled() || isFinishing() || isDestroyed()) {
                            return;
                        }
                        showMessage("Could not connect to server");
                    }
                });
    }

    private void confirmAction(BandInvitationDto invitation, boolean accept) {
        if (actionInProgress) {
            return;
        }
        String title = accept ? "Accept invitation?" : "Reject invitation?";
        String message = accept ? "Do you want to join " + invitation.getBandName() + "?" : "Do you want to reject the invitation from " + invitation.getBandName() + "?";
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton(accept ? "Accept" : "Reject", (dialog, which) -> {
            respondToInvitation(invitation, accept);}).setNegativeButton("Cancel", null).show();
    }

    private void respondToInvitation(BandInvitationDto invitation, boolean accept) {
        if (actionInProgress) {
            return;
        }
        actionInProgress = true;
        invitationAdapter.setActionsEnabled(false);
        Call<Void> actionCall;
        if (accept) {
            actionCall = ApiClient.getApiService().acceptInvitation(invitation.getBandId(), invitation.getId());
        } else {
            actionCall = ApiClient.getApiService().rejectInvitation(invitation.getBandId(), invitation.getId());
        }
        actionCall.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                actionInProgress = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (response.isSuccessful()) {
                    showMessage(accept ? "Invitation accepted" : "Invitation rejected");
                } else if (response.code() == 409) {
                    showMessage("Invitation is no longer actionable");
                } else if (response.code() == 403) {
                    showMessage("You do not have permission");
                } else if (response.code() == 404) {
                    showMessage("Invitation no longer exists");
                } else {
                    showMessage("Server error: " + response.code());
                }
                loadInvitations();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                actionInProgress = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                showMessage("Could not connect to server");
                loadInvitations();
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (invitationsCall != null) {
            invitationsCall.cancel();
        }
        super.onDestroy();
    }
}