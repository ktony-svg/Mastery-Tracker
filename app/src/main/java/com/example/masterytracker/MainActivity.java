package com.example.masterytracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masterytracker.adapters.HobbyAdapter;
import com.example.masterytracker.database.DatabaseHelper;
import com.example.masterytracker.models.Hobby;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements HobbyAdapter.OnHobbyClickListener {

    private RecyclerView recyclerView;
    private HobbyAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmpty, tvTotalHobbies, tvTotalHours, tvWelcome;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check registration
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isRegistered = prefs.getBoolean("is_registered", false);

        if (!isRegistered) {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));

        dbHelper = DatabaseHelper.getInstance(this);

        recyclerView = findViewById(R.id.recyclerViewHobbies);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTotalHobbies = findViewById(R.id.tvTotalHobbies);
        tvTotalHours = findViewById(R.id.tvTotalHours);
        tvWelcome = findViewById(R.id.tvWelcome);
        fabAdd = findViewById(R.id.fabAddHobby);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Set welcome message
        String name = prefs.getString("user_name", "User");
        tvWelcome.setText("Welcome " + name + "!");

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditHobbyActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHobbies();
    }

    private void loadHobbies() {
        List<Hobby> hobbies = dbHelper.getAllHobbies();

        if (adapter == null) {
            adapter = new HobbyAdapter(hobbies, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateHobbies(hobbies);
        }

        if (hobbies.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        // Update stats
        tvTotalHobbies.setText(String.valueOf(hobbies.size()));
        long totalSeconds = 0;
        for (Hobby h : hobbies) totalSeconds += h.getTotalSeconds();
        long totalHours = totalSeconds / 3600;
        tvTotalHours.setText(String.valueOf(totalHours));
    }

    @Override
    public void onHobbyClick(Hobby hobby) {
        Intent intent = new Intent(this, HobbyDetailActivity.class);
        intent.putExtra("HOBBY_ID", hobby.getId());
        startActivity(intent);
    }

    @Override
    public void onHobbyLongClick(Hobby hobby) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Hobby")
                .setMessage("Delete \"" + hobby.getName() + "\" and all its sessions? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteHobby(hobby.getId());
                    loadHobbies();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About Mastery Tracker")
                .setMessage("Track your journey to mastery!\n\n" +
                        "Based on the 10,000 hour rule — the idea that deliberate practice " +
                        "over approximately 10,000 hours leads to mastery in any skill.\n\n" +
                        "• Tap a hobby to view details & start a session\n" +
                        "• Long-press a hobby to delete it\n" +
                        "• Long-press a session to delete it")
                .setPositiveButton("Got it!", null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out? This will reset your profile (hobbies will remain).")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.clear(); // Reset profile info
                    editor.apply();

                    Intent intent = new Intent(this, RegisterActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
