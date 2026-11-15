package com.example.bandflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandflow.R;
import com.example.bandflow.model.Band;
import com.example.bandflow.model.MyBandItem;

import java.util.ArrayList;
import java.util.List;

public class MyBandsAdapter extends RecyclerView.Adapter<MyBandsAdapter.MyBandViewHolder> {
    private List<MyBandItem> items = new ArrayList<>();

    public void setData(List<MyBandItem> items){
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MyBandViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_band, parent, false);
        return new MyBandViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyBandViewHolder holder, int position) {
        MyBandItem item = items.get(position);
        Band band = item.getBand();
        holder.bandNameText.setText(band.getName());
        holder.bandRoleText.setText(item.getRole().name());

        String genres = band.getGenresPlaying().toString().replace("[", "").replace("]", "");
        holder.bandGenresText.setText(genres);
        holder.bandLocationText.setText(band.getLocation());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBandClick(band.getId());
            }
        });
    }

    @Override
    public int getItemCount(){
        return items.size();
    }

    static class MyBandViewHolder extends RecyclerView.ViewHolder {
        TextView bandNameText;
        TextView bandRoleText;
        TextView bandGenresText;
        TextView bandLocationText;

        public MyBandViewHolder(@NonNull View itemView) {
            super(itemView);
            bandNameText = itemView.findViewById(R.id.bandNameText);
            bandRoleText = itemView.findViewById(R.id.bandRoleText);
            bandGenresText = itemView.findViewById(R.id.bandGenresText);
            bandLocationText = itemView.findViewById(R.id.bandLocationText);
        }
    }

    public interface OnBandClickListener {
        void onBandClick(int bandId);
    }

    private OnBandClickListener listener;
    public void setOnBandClickListener(OnBandClickListener listener) {
        this.listener = listener;
    }
}