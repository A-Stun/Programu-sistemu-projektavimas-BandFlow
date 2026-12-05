package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.api.dto.MusicianSearchResultDto;
import com.example.bandflow.api.dto.UserInstrumentDto;
import com.example.bandflow.model.Genre;

import java.util.ArrayList;
import java.util.List;

public class MusicianSearchAdapter extends RecyclerView.Adapter<MusicianSearchAdapter.ViewHolder> {
    private final List<MusicianSearchResultDto> musicians = new ArrayList<>();
    private OnInviteClickListener listener;

    public interface OnInviteClickListener {
        void onInviteClick(MusicianSearchResultDto musician);
    }
    public void setOnInviteClickListener(OnInviteClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<MusicianSearchResultDto> data) {
        musicians.clear();
        musicians.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_musician_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MusicianSearchResultDto musician = musicians.get(position);
        holder.nameText.setText(musician.getName());
        holder.locationText.setText(musician.getLocation());
        List<String> instruments = new ArrayList<>();

        if (musician.getInstruments() != null) {
            for (UserInstrumentDto instrument : musician.getInstruments()) {
                instruments.add(instrument.getInstrument().name() + " - " + instrument.getExperienceLevel().name());
            }
        }

        holder.instrumentsText.setText("Instruments:\n" + (instruments.isEmpty() ? "Not specified" : String.join("\n", instruments)));
        List<String> genres = new ArrayList<>();

        if (musician.getFavouriteGenres() != null) {
            for (Genre genre : musician.getFavouriteGenres()) {
                genres.add(genre.name());
            }
        }

        holder.genresText.setText("Favourite genres:\n" + (genres.isEmpty() ? "Not specified" : String.join(", ", genres)));
        String description = musician.getDescription();
        holder.descriptionText.setText("About me:\n" + (description == null || description.trim().isEmpty() ? "No description provided" : description));
        holder.inviteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInviteClick(musician);
            }
        });
    }

    @Override
    public int getItemCount() {
        return musicians.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView locationText;
        TextView instrumentsText;
        TextView genresText;
        TextView descriptionText;
        Button inviteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.musicianNameText);
            locationText = itemView.findViewById(R.id.musicianLocationText);
            instrumentsText = itemView.findViewById(R.id.musicianInstrumentsText);
            genresText = itemView.findViewById(R.id.musicianGenresText);
            descriptionText = itemView.findViewById(R.id.musicianDescriptionText);
            inviteButton = itemView.findViewById(R.id.inviteButton);
        }
    }
}