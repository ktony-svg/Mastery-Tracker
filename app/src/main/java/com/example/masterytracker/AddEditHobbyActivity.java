package com.example.masterytracker;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.masterytracker.database.DatabaseHelper;
import com.example.masterytracker.models.Hobby;

public class AddEditHobbyActivity extends AppCompatActivity {

    private EditText etName, etDescription;
    private Spinner spinnerCategory;
    private GridLayout emojiGrid;
    private Button btnSave;
    private TextView tvTitle;

    private DatabaseHelper dbHelper;
    private long hobbyId = -1;
    private String selectedEmoji = "🎯";

    private static final String[] EMOJIS = {
            "🎯", "🎸", "🎹", "🎨", "✍️", "📚", "🏃", "🧘",
            "🎭", "🎬", "📷", "🎤", "🎻", "🏊", "🚴", "🍳",
            "🌱", "🧩", "⚽", "🏀", "🎾", "🥊", "🎮", "🎲",
            "🔭", "🔬", "💻", "🛠️", "✂️", "🎀", "🌍", "🦋"
    };

    private static final String[] CATEGORIES = {
            "Music", "Art & Design", "Sports & Fitness", "Programming",
            "Writing", "Language", "Cooking", "Science", "Gaming",
            "Crafts", "Performance", "Education", "Physical", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_hobby);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = DatabaseHelper.getInstance(this);
        hobbyId = getIntent().getLongExtra("HOBBY_ID", -1);

        etName = findViewById(R.id.etHobbyName);
        etDescription = findViewById(R.id.etHobbyDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        emojiGrid = findViewById(R.id.emojiGrid);
        btnSave = findViewById(R.id.btnSaveHobby);
        tvTitle = findViewById(R.id.tvFormTitle);

        setupCategorySpinner();
        setupEmojiGrid();

        if (hobbyId != -1) {
            tvTitle.setText("Edit Hobby");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Hobby");
            loadExistingHobby();
        } else {
            tvTitle.setText("New Hobby");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add Hobby");
        }

        btnSave.setOnClickListener(v -> saveHobby());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupEmojiGrid() {
        for (String emoji : EMOJIS) {
            TextView tv = new TextView(this);
            tv.setText(emoji);
            tv.setTextSize(28);
            tv.setPadding(12, 12, 12, 12);
            tv.setClickable(true);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = GridLayout.LayoutParams.WRAP_CONTENT;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            tv.setLayoutParams(params);

            tv.setOnClickListener(v -> {
                selectedEmoji = emoji;
                highlightSelectedEmoji(tv);
            });

            emojiGrid.addView(tv);
        }
    }

    private void highlightSelectedEmoji(TextView selected) {
        for (int i = 0; i < emojiGrid.getChildCount(); i++) {
            View child = emojiGrid.getChildAt(i);
            child.setBackgroundResource(0);
        }
        selected.setBackgroundResource(R.drawable.bg_emoji_selected);
    }

    private void loadExistingHobby() {
        Hobby hobby = dbHelper.getHobbyById(hobbyId);
        if (hobby != null) {
            etName.setText(hobby.getName());
            etDescription.setText(hobby.getDescription());
            selectedEmoji = hobby.getIconEmoji() != null ? hobby.getIconEmoji() : "🎯";

            String cat = hobby.getCategory();
            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equals(cat)) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }

            // Highlight the matching emoji
            for (int i = 0; i < emojiGrid.getChildCount(); i++) {
                View v = emojiGrid.getChildAt(i);
                if (v instanceof TextView) {
                    String em = ((TextView) v).getText().toString();
                    if (em.equals(selectedEmoji)) {
                        v.setBackgroundResource(R.drawable.bg_emoji_selected);
                    }
                }
            }
        }
    }

    private void saveHobby() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Please enter a name");
            etName.requestFocus();
            return;
        }

        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (hobbyId == -1) {
            Hobby hobby = new Hobby(name, description, category, selectedEmoji);
            dbHelper.insertHobby(hobby);
            Toast.makeText(this, "Hobby added! Start your journey 🚀", Toast.LENGTH_SHORT).show();
        } else {
            Hobby hobby = dbHelper.getHobbyById(hobbyId);
            if (hobby != null) {
                hobby.setName(name);
                hobby.setDescription(description);
                hobby.setCategory(category);
                hobby.setIconEmoji(selectedEmoji);
                dbHelper.updateHobby(hobby);
                Toast.makeText(this, "Hobby updated!", Toast.LENGTH_SHORT).show();
            }
        }
        finish();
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
