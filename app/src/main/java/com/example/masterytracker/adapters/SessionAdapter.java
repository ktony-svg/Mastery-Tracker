package com.example.masterytracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masterytracker.R;
import com.example.masterytracker.models.Session;

import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    private List<Session> sessions;
    private OnSessionLongClickListener listener;

    public interface OnSessionLongClickListener {
        void onSessionLongClick(Session session);
    }

    public SessionAdapter(List<Session> sessions, OnSessionLongClickListener listener) {
        this.sessions = sessions;
        this.listener = listener;
    }

    public void updateSessions(List<Session> newSessions) {
        this.sessions = newSessions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        holder.bind(sessions.get(position));
    }

    @Override
    public int getItemCount() { return sessions.size(); }

    class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTime, tvDuration, tvNotes;

        SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvSessionDate);
            tvTime = itemView.findViewById(R.id.tvSessionTime);
            tvDuration = itemView.findViewById(R.id.tvSessionDuration);
            tvNotes = itemView.findViewById(R.id.tvSessionNotes);
        }

        void bind(Session session) {
            tvDate.setText(session.getFormattedDate());
            tvTime.setText(session.getFormattedTime());
            tvDuration.setText(session.getFormattedDuration());
            if (session.getNotes() != null && !session.getNotes().isEmpty()) {
                tvNotes.setText(session.getNotes());
                tvNotes.setVisibility(View.VISIBLE);
            } else {
                tvNotes.setVisibility(View.GONE);
            }
            itemView.setOnLongClickListener(v -> {
                listener.onSessionLongClick(session);
                return true;
            });
        }
    }
}
