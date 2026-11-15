package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.model.UserInstrument;

import java.util.ArrayList;
import java.util.List;

public class ProfileInstrumentAdapter extends RecyclerView.Adapter<ProfileInstrumentAdapter.ViewHolder> {
    private final List<UserInstrument> instruments = new ArrayList<>();
    public interface OnRemoveClickListener {
        void onRemove(UserInstrument userInstrument);
    }

    private OnRemoveClickListener removeListener;
    public void setOnRemoveClickListener(OnRemoveClickListener removeListener) {
        this.removeListener = removeListener;
    }

    public void setData(List<UserInstrument> newInstruments) {
        instruments.clear();
        instruments.addAll(newInstruments);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profile_instrument, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserInstrument userInstrument = instruments.get(position);
        String text = userInstrument.getInstrument().name() + " — " + userInstrument.getExperienceLevel().name();
        holder.instrumentText.setText(text);
        holder.removeInstrumentButton.setOnClickListener(v -> {
            if (removeListener != null) {
                removeListener.onRemove(userInstrument);
            }
        });
    }

    @Override
    public int getItemCount() {
        return instruments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView instrumentText;
        Button removeInstrumentButton;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            instrumentText = itemView.findViewById(R.id.instrumentText);
            removeInstrumentButton = itemView.findViewById(R.id.removeInstrumentButton);
        }
    }
}