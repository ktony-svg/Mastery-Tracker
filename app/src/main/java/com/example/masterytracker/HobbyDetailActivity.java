package com.example.masterytracker;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.core.content.ContextCompat;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.masterytracker.database.DatabaseHelper;
import com.example.masterytracker.models.Hobby;
import com.example.masterytracker.models.Session;
import com.example.masterytracker.utils.TimerUtils;

public class HobbyDetailActivity extends AppCompatActivity {

    private long hobbyId;
    private Hobby hobby;
    private DatabaseHelper dbHelper;

    // Views
    private TextView tvEmoji, tvName, tvCategory, tvTotalTime, tvPercentage;
    private TextView tvRemaining, tvTimer, tvSessionCount;
    private TextView tvExtraStats; // New View for extra parameters
    private ProgressBar progressBar;
    private Button btnStartStop, btnViewSessions;

    // Timer state
    private boolean isRunning = false;
    private long elapsedSeconds = 0;
    private long timerStartTime = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hobby_detail);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = DatabaseHelper.getInstance(this);
        hobbyId = getIntent().getLongExtra("HOBBY_ID", -1);

        if (hobbyId == -1) {
            finish();
            return;
        }

        initViews();
        setupTimer();
        setupButtons();
    }

    private void initViews() {
        tvEmoji = findViewById(R.id.tvDetailEmoji);
        tvName = findViewById(R.id.tvDetailName);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvTotalTime = findViewById(R.id.tvDetailTotalTime);
        tvPercentage = findViewById(R.id.tvDetailPercentage);
        tvRemaining = findViewById(R.id.tvDetailRemaining);
        tvTimer = findViewById(R.id.tvTimer);
        tvSessionCount = findViewById(R.id.tvSessionCount);
        tvExtraStats = findViewById(R.id.tvExtraStats); // Assuming this is added to layout or reused
        progressBar = findViewById(R.id.progressBarDetail);
        btnStartStop = findViewById(R.id.btnStartStop);
        btnViewSessions = findViewById(R.id.btnViewSessions);
    }

    private void setupTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    long now = System.currentTimeMillis();
                    elapsedSeconds = (now - timerStartTime) / 1000;
                    tvTimer.setText(TimerUtils.formatDuration(elapsedSeconds));
                    handler.postDelayed(this, 1000);
                }
            }
        };
    }

    private void setupButtons() {
        btnStartStop.setOnClickListener(v -> {
            if (isRunning) {
                stopTimer();
            } else {
                startTimer();
            }
        });

        btnViewSessions.setOnClickListener(v -> {
            Intent intent = new Intent(this, SessionsActivity.class);
            intent.putExtra("HOBBY_ID", hobbyId);
            startActivity(intent);
        });
    }

    private void startTimer() {
        isRunning = true;
        timerStartTime = System.currentTimeMillis() - (elapsedSeconds * 1000);
        btnStartStop.setText("⏹ Stop Session");
        btnStartStop.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorStop)));
        handler.post(timerRunnable);
    }

    private void stopTimer() {
        isRunning = false;
        handler.removeCallbacks(timerRunnable);
        btnStartStop.setText("▶ Start Session");
        btnStartStop.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorStart)));

        if (elapsedSeconds > 0) {
            showSaveSessionDialog();
        }
    }

    private void showSaveSessionDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_save_session, null);
        EditText etNotes = dialogView.findViewById(R.id.etSessionNotes);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        EditText etItemsLearned = dialogView.findViewById(R.id.etItemsLearned);
        TextView tvDurationSummary = dialogView.findViewById(R.id.tvDurationSummary);
        TextView tvItemsLearnedLabel = dialogView.findViewById(R.id.tvItemsLearnedLabel);
        
        tvDurationSummary.setText("Session duration: " + TimerUtils.formatDuration(elapsedSeconds));

        // Adjust label based on category if needed
        if (hobby != null && "Physical".equalsIgnoreCase(hobby.getCategory())) {
            tvItemsLearnedLabel.setText("Workouts completed");
        } else if (hobby != null && "Music".equalsIgnoreCase(hobby.getCategory())) {
            tvItemsLearnedLabel.setText("New songs learned");
        }

        new AlertDialog.Builder(this)
                .setTitle("Save Session")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String notes = etNotes.getText().toString().trim();
                    String caloriesStr = etCalories.getText().toString().trim();
                    String itemsStr = etItemsLearned.getText().toString().trim();
                    
                    double calories = caloriesStr.isEmpty() ? 0 : Double.parseDouble(caloriesStr);
                    int items = itemsStr.isEmpty() ? 0 : Integer.parseInt(itemsStr);
                    
                    long now = System.currentTimeMillis();
                    Session session = new Session(
                            hobbyId,
                            elapsedSeconds,
                            now - (elapsedSeconds * 1000),
                            now,
                            notes
                    );
                    session.setCalories(calories);
                    session.setItemsLearned(items);
                    
                    dbHelper.insertSession(session);
                    elapsedSeconds = 0;
                    tvTimer.setText("00:00:00");
                    loadHobbyData();
                    Toast.makeText(this, "Session saved! Great work!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Discard", (dialog, which) -> {
                    elapsedSeconds = 0;
                    tvTimer.setText("00:00:00");
                })
                .setCancelable(false)
                .show();
    }

    private void loadHobbyData() {
        hobby = dbHelper.getHobbyById(hobbyId);
        if (hobby == null) {
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(hobby.getName());
        }

        tvEmoji.setText(hobby.getIconEmoji() != null ? hobby.getIconEmoji() : "🎯");
        tvName.setText(hobby.getName());
        tvCategory.setText(hobby.getCategory() != null ? hobby.getCategory() : "General");
        tvTotalTime.setText(hobby.getFormattedTotalTime());
        tvPercentage.setText(String.format("%.2f%%", hobby.getMasteryPercentage()));
        tvRemaining.setText(hobby.getFormattedRemainingTime() + " to mastery");
        progressBar.setProgress((int) hobby.getMasteryPercentage());

        int sessionCount = dbHelper.getTotalSessionsForHobby(hobbyId);
        tvSessionCount.setText(sessionCount + " session" + (sessionCount != 1 ? "s" : ""));
        
        // Update extra stats display
        StringBuilder extraStats = new StringBuilder();
        if (hobby.getTotalCalories() > 0) {
            extraStats.append(String.format("%.1f kcal burnt", hobby.getTotalCalories()));
        }
        if (hobby.getItemsLearned() > 0) {
            if (extraStats.length() > 0) extraStats.append(" • ");
            String unit = "items";
            if ("Music".equalsIgnoreCase(hobby.getCategory())) unit = "songs";
            else if ("Physical".equalsIgnoreCase(hobby.getCategory())) unit = "activities";
            extraStats.append(hobby.getItemsLearned()).append(" ").append(unit).append(" learned");
        }
        
        if (tvExtraStats != null) {
            tvExtraStats.setText(extraStats.toString());
            tvExtraStats.setVisibility(extraStats.length() > 0 ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHobbyData();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) {
            // Keep timer state in background — it persists via elapsedSeconds
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timerRunnable);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_hobby_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, AddEditHobbyActivity.class);
            intent.putExtra("HOBBY_ID", hobbyId);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (isRunning) {
            new AlertDialog.Builder(this)
                    .setTitle("Session in progress")
                    .setMessage("Stop the current session before going back?")
                    .setPositiveButton("Stop & Save", (d, w) -> {
                        stopTimer();
                    })
                    .setNegativeButton("Discard", (d, w) -> {
                        isRunning = false;
                        handler.removeCallbacks(timerRunnable);
                        elapsedSeconds = 0;
                        super.onBackPressed();
                    })
                    .setNeutralButton("Cancel", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}
