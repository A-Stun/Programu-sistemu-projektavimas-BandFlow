package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.SearchResult;

import java.util.List;
import java.util.Map;

public class BandSearchAdapter extends RecyclerView.Adapter<BandSearchAdapter.BandViewHolder> {
    private List<SearchResult> results;
    private Map<Integer, Band> bands;
    private OnJoinRequestClickListener listener;
    public BandSearchAdapter(List<SearchResult> results, Map<Integer, Band> bands) {
        this.results = results;
        this.bands = bands;
    }

    public interface OnJoinRequestClickListener {
        void onJoinRequestClick(Listing listing);
    }
    public void setOnJoinRequestClickListener(OnJoinRequestClickListener listener) {
        this.listener = listener;
    }
    public void setData(List<SearchResult> results, Map<Integer, Band> bands) {
        this.results = results;
        this.bands = bands;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BandViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_band_search_result, parent, false);
        return new BandViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BandViewHolder holder, int position) {
        SearchResult result = results.get(position);
        Listing listing = result.getListing();
        Band band = null;
        if (listing.getBandId() != null) {
            band = bands.get(listing.getBandId());
        }

        if (band != null) {
            holder.bandNameText.setText(band.getName());
        }
        else {
            holder.bandNameText.setText("Unknown band");
        }

        holder.descriptionText.setText(listing.getDescription());
        holder.instrumentText.setText("Instrument: " + listing.getInstrument());
        holder.genresText.setText("Genres: " + listing.getGenres());
        holder.experienceText.setText("Experience: " + listing.getExperienceLevel());
        holder.locationText.setText("Location: " + listing.getLocation());
        holder.matchText.setText("Match: " + result.getScore() + "/3");
        holder.requestToJoinButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onJoinRequestClick(listing);
            }
        });
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class BandViewHolder extends RecyclerView.ViewHolder {
        TextView bandNameText;
        TextView descriptionText;
        TextView instrumentText;
        TextView genresText;
        TextView experienceText;
        TextView locationText;
        TextView matchText;
        Button requestToJoinButton;
        public BandViewHolder(@NonNull View itemView) {
            super(itemView);
            bandNameText = itemView.findViewById(R.id.bandNameText);
            descriptionText = itemView.findViewById(R.id.descriptionText);
            instrumentText = itemView.findViewById(R.id.instrumentText);
            genresText = itemView.findViewById(R.id.genresText);
            experienceText = itemView.findViewById(R.id.experienceText);
            locationText = itemView.findViewById(R.id.locationText);
            matchText = itemView.findViewById(R.id.matchText);
            requestToJoinButton = itemView.findViewById(R.id.requestToJoinButton);
        }
    }
}