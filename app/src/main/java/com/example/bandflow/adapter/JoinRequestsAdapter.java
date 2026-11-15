package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.model.JoinRequestItem;
import com.example.bandflow.model.UserInstrument;

import java.util.ArrayList;
import java.util.List;

public class JoinRequestsAdapter extends RecyclerView.Adapter<JoinRequestsAdapter.JoinRequestViewHolder> {
    private List<JoinRequestItem> items = new ArrayList<>();
    private OnRequestActionListener listener;
    public interface OnRequestActionListener {
        void onAccept(JoinRequestItem item);
        void onReject(JoinRequestItem item);
    }
    public void setOnRequestActionListener(OnRequestActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<JoinRequestItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JoinRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_join_request, parent, false);
        return new JoinRequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JoinRequestViewHolder holder, int position) {
        JoinRequestItem item = items.get(position);
        holder.requestUserNameText.setText(item.getUser().getName());
        holder.requestLocationText.setText(item.getUser().getLocation());
        StringBuilder instrumentsText = new StringBuilder();
        for (UserInstrument userInstrument : item.getInstruments()) {
            if (instrumentsText.length() > 0) {
                instrumentsText.append(", ");
            }
            instrumentsText.append(userInstrument.getInstrument()).append(" - ").append(userInstrument.getExperienceLevel());
        }
        holder.requestInstrumentText.setText(instrumentsText.toString());
        holder.acceptRequestButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAccept(item);
            }
        });

        holder.rejectRequestButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReject(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class JoinRequestViewHolder extends RecyclerView.ViewHolder {
        TextView requestUserNameText;
        TextView requestInstrumentText;
        TextView requestLocationText;
        Button acceptRequestButton;
        Button rejectRequestButton;

        public JoinRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            requestUserNameText = itemView.findViewById(R.id.requestUserNameText);
            requestInstrumentText = itemView.findViewById(R.id.requestInstrumentText);
            requestLocationText = itemView.findViewById(R.id.requestLocationText);
            acceptRequestButton = itemView.findViewById(R.id.acceptRequestButton);
            rejectRequestButton = itemView.findViewById(R.id.rejectRequestButton);
        }
    }
}