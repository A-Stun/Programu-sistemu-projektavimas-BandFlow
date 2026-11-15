package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.model.BandMemberItem;
import com.example.bandflow.model.BandRole;
import com.example.bandflow.model.UserInstrument;

import java.util.ArrayList;
import java.util.List;

public class BandMembersAdapter extends RecyclerView.Adapter<BandMembersAdapter.MemberViewHolder> {
    private List<BandMemberItem> items = new ArrayList<>();
    private boolean currentUserIsAdmin;
    public void setData(List<BandMemberItem> items, boolean currentUserIsAdmin) {
        this.items = items;
        this.currentUserIsAdmin = currentUserIsAdmin;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_band_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        BandMemberItem item = items.get(position);
        holder.memberNameText.setText(item.getUser().getName());
        holder.memberRoleText.setText(item.getRole().name());
        StringBuilder instrumentsText = new StringBuilder();
        for (UserInstrument userInstrument : item.getInstruments()) {
            if (instrumentsText.length() > 0) {
                instrumentsText.append(", ");
            }
            instrumentsText.append(userInstrument.getInstrument()).append(" - ").append(userInstrument.getExperienceLevel());
        }
        holder.memberInstrumentText.setText(instrumentsText.toString());
        if (currentUserIsAdmin && item.getRole() != BandRole.ADMIN) {
            holder.removeMemberButton.setVisibility(View.VISIBLE);
        } else {
            holder.removeMemberButton.setVisibility(View.GONE);
        }

        holder.removeMemberButton.setOnClickListener(v -> {
            if (removeListener != null) {
                removeListener.onRemoveMember(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {

        TextView memberNameText;
        TextView memberRoleText;
        TextView memberInstrumentText;
        Button removeMemberButton;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            memberNameText = itemView.findViewById(R.id.memberNameText);
            memberRoleText = itemView.findViewById(R.id.memberRoleText);
            memberInstrumentText = itemView.findViewById(R.id.memberInstrumentText);
            removeMemberButton = itemView.findViewById(R.id.removeMemberButton);
        }
    }

    private OnRemoveMemberClickListener removeListener;
    public interface OnRemoveMemberClickListener {
        void onRemoveMember(BandMemberItem item);
    }
    public void setOnRemoveMemberClickListener(OnRemoveMemberClickListener listener) {
        this.removeListener = listener;
    }
}