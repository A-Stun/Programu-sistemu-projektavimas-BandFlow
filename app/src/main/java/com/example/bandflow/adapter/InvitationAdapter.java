package com.example.bandflow.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.api.dto.BandInvitationDto;
import com.example.bandflow.model.InvitationStatus;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InvitationAdapter extends RecyclerView.Adapter<InvitationAdapter.ViewHolder> {
    private final List<BandInvitationDto> invitations = new ArrayList<>();
    private OnInvitationActionListener listener;
    private boolean actionsEnabled = true;

    public interface OnInvitationActionListener {
        void onAccept(BandInvitationDto invitation);

        void onReject(BandInvitationDto invitation);
    }

    public void setOnInvitationActionListener(OnInvitationActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<BandInvitationDto> data) {
        invitations.clear();
        invitations.addAll(data);
        notifyDataSetChanged();
    }

    public void setActionsEnabled(boolean enabled) {
        actionsEnabled = enabled;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invitation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BandInvitationDto invitation = invitations.get(position);
        holder.bandNameText.setText(invitation.getBandName());
        holder.locationText.setText(invitation.getBandLocation());
        holder.messageText.setText(invitation.getInvitedByName() + " invited you to join " + invitation.getBandName() + ".");
        holder.dateText.setText(formatDate(invitation.getCreatedAt()));

        boolean pending = invitation.getStatus() == InvitationStatus.PENDING;

        holder.actionsLayout.setVisibility(pending ? View.VISIBLE : View.GONE);

        holder.acceptButton.setEnabled(actionsEnabled && pending);
        holder.rejectButton.setEnabled(actionsEnabled && pending);

        if (invitation.getStatus() == InvitationStatus.PENDING) {
            holder.statusText.setText("Pending");
            holder.statusText.setTextColor(Color.parseColor("#B26A00"));
        } else if (invitation.getStatus() == InvitationStatus.ACCEPTED) {
            holder.statusText.setText("Invitation accepted");
            holder.statusText.setTextColor(Color.parseColor("#2E7D32"));
        } else if (invitation.getStatus() == InvitationStatus.REJECTED) {
            holder.statusText.setText("Invitation rejected");
            holder.statusText.setTextColor(Color.parseColor("#C62828"));
        }

        holder.acceptButton.setOnClickListener(v -> {
            if (listener != null && actionsEnabled && pending) {
                listener.onAccept(invitation);
            }
        });

        holder.rejectButton.setOnClickListener(v -> {
            if (listener != null && actionsEnabled && pending) {
                listener.onReject(invitation);
            }
        });
    }

    private String formatDate(String date) {
        if (date == null || date.isEmpty()) {
            return "";
        }
        try {
            return Instant.parse(date).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            return date;
        }
    }

    @Override
    public int getItemCount() {
        return invitations.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView bandNameText;
        TextView locationText;
        TextView messageText;
        TextView dateText;
        TextView statusText;
        LinearLayout actionsLayout;
        Button acceptButton;
        Button rejectButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            bandNameText = itemView.findViewById(R.id.invitationBandNameText);
            locationText = itemView.findViewById(R.id.invitationLocationText);
            messageText = itemView.findViewById(R.id.invitationMessageText);
            dateText = itemView.findViewById(R.id.invitationDateText);
            statusText = itemView.findViewById(R.id.invitationStatusText);
            actionsLayout = itemView.findViewById(R.id.invitationActionsLayout);
            acceptButton = itemView.findViewById(R.id.acceptInvitationButton);
            rejectButton = itemView.findViewById(R.id.rejectInvitationButton);
        }
    }
}