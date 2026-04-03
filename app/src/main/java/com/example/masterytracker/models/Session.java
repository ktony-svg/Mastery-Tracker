package com.example.masterytracker.models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Session {
    private long id;
    private long hobbyId;
    private long durationSeconds;
    private long startTime;
    private long endTime;
    private String notes;
    
    // New parameters
    private double calories;
    private int itemsLearned;

    public Session() {}

    public Session(long hobbyId, long durationSeconds, long startTime, long endTime, String notes) {
        this.hobbyId = hobbyId;
        this.durationSeconds = durationSeconds;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHobbyId() { return hobbyId; }
    public void setHobbyId(long hobbyId) { this.hobbyId = hobbyId; }

    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }

    public int getItemsLearned() { return itemsLearned; }
    public void setItemsLearned(int itemsLearned) { this.itemsLearned = itemsLearned; }

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date(startTime));
    }

    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(new Date(startTime));
    }

    public String getFormattedDuration() {
        return Hobby.formatSeconds(durationSeconds);
    }
}
