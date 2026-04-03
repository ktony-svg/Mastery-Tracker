package com.example.masterytracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masterytracker.R;
import com.example.masterytracker.models.Hobby;

import java.util.List;

public class HobbyAdapter extends RecyclerView.Adapter<HobbyAdapter.HobbyViewHolder> {

    private List<Hobby> hobbies;
    private OnHobbyClickListener listener;

    public interface OnHobbyClickListener {
        void onHobbyClick(Hobby hobby);
        void onHobbyLongClick(Hobby hobby);
    }

    public HobbyAdapter(List<Hobby> hobbies, OnHobbyClickListener listener) {
        this.hobbies = hobbies;
        this.listener = listener;
    }

    public void updateHobbies(List<Hobby> newHobbies) {
        this.hobbies = newHobbies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HobbyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hobby, parent, false);
        return new HobbyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HobbyViewHolder holder, int position) {
        Hobby hobby = hobbies.get(position);
        holder.bind(hobby);
    }

    @Override
    public int getItemCount() { return hobbies.size(); }

    class HobbyViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvCategory, tvTotalTime, tvPercentage, tvRemaining;
        ProgressBar progressBar;

        HobbyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvHobbyEmoji);
            tvName = itemView.findViewById(R.id.tvHobbyName);
            tvCategory = itemView.findViewById(R.id.tvHobbyCategory);
            tvTotalTime = itemView.findViewById(R.id.tvTotalTime);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
            progressBar = itemView.findViewById(R.id.progressBarMastery);
        }

        void bind(Hobby hobby) {
            tvEmoji.setText(hobby.getIconEmoji() != null ? hobby.getIconEmoji() : "🎯");
            tvName.setText(hobby.getName());
            tvCategory.setText(hobby.getCategory() != null ? hobby.getCategory() : "General");
            tvTotalTime.setText(hobby.getFormattedTotalTime());

            int progress = (int) hobby.getMasteryPercentage();
            progressBar.setProgress(progress);
            tvPercentage.setText(String.format("%.1f%%", hobby.getMasteryPercentage()));
            tvRemaining.setText(hobby.getFormattedRemainingTime() + " remaining");

            itemView.setOnClickListener(v -> listener.onHobbyClick(hobby));
            itemView.setOnLongClickListener(v -> {
                listener.onHobbyLongClick(hobby);
                return true;
            });
        }
    }
}
