package com.example.masterytracker;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masterytracker.adapters.SessionAdapter;
import com.example.masterytracker.database.DatabaseHelper;
import com.example.masterytracker.models.Hobby;
import com.example.masterytracker.models.Session;

import java.util.List;

public class SessionsActivity extends AppCompatActivity implements SessionAdapter.OnSessionLongClickListener {

    private RecyclerView recyclerView;
    private SessionAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty, tvTotalSessions, tvTotalTime;
    private long hobbyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sessions);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = DatabaseHelper.getInstance(this);
        hobbyId = getIntent().getLongExtra("HOBBY_ID", -1);

        recyclerView = findViewById(R.id.recyclerViewSessions);
        tvEmpty = findViewById(R.id.tvSessionsEmpty);
        tvTotalSessions = findViewById(R.id.tvTotalSessions);
        tvTotalTime = findViewById(R.id.tvTotalSessionTime);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Hobby hobby = dbHelper.getHobbyById(hobbyId);
        if (hobby != null && getSupportActionBar() != null) {
            getSupportActionBar().setTitle(hobby.getName() + " — Sessions");
        }

        loadSessions();
    }

    private void loadSessions() {
        List<Session> sessions = dbHelper.getSessionsForHobby(hobbyId);

        if (adapter == null) {
            adapter = new SessionAdapter(sessions, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateSessions(sessions);
        }

        if (sessions.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        tvTotalSessions.setText(sessions.size() + " session" + (sessions.size() != 1 ? "s" : ""));
        long total = 0;
        for (Session s : sessions) total += s.getDurationSeconds();
        tvTotalTime.setText("Total: " + com.example.masterytracker.models.Hobby.formatSeconds(total));
    }

    @Override
    public void onSessionLongClick(Session session) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Session")
                .setMessage("Delete this session (" + session.getFormattedDuration() + ")?\nThis will subtract the stats from your total.")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteSession(session.getId(), session.getHobbyId(), session.getDurationSeconds(), session.getCalories(), session.getItemsLearned());
                    loadSessions();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
