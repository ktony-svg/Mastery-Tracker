package com.example.masterytracker.models;

public class Hobby {
    private long id;
    private String name;
    private String description;
    private String category;
    private long totalSeconds;
    private String iconEmoji;
    private long createdAt;
    
    // Additional parameters
    private double totalCalories;
    private int itemsLearned; // e.g., songs for music, recipes for cooking
    
    private static final long MASTERY_SECONDS = 10000L * 3600L; // 10,000 hours in seconds

    public Hobby() {}

    public Hobby(String name, String description, String category, String iconEmoji) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.iconEmoji = iconEmoji;
        this.totalSeconds = 0;
        this.totalCalories = 0;
        this.itemsLearned = 0;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getTotalSeconds() { return totalSeconds; }
    public void setTotalSeconds(long totalSeconds) { this.totalSeconds = totalSeconds; }

    public String getIconEmoji() { return iconEmoji; }
    public void setIconEmoji(String iconEmoji) { this.iconEmoji = iconEmoji; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }

    public int getItemsLearned() { return itemsLearned; }
    public void setItemsLearned(int itemsLearned) { this.itemsLearned = itemsLearned; }

    public double getMasteryPercentage() {
        return Math.min(100.0, (totalSeconds * 100.0) / MASTERY_SECONDS);
    }

    public long getRemainingSeconds() {
        return Math.max(0, MASTERY_SECONDS - totalSeconds);
    }

    public String getFormattedTotalTime() {
        return formatSeconds(totalSeconds);
    }

    public String getFormattedRemainingTime() {
        return formatSeconds(getRemainingSeconds());
    }

    public static String formatSeconds(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, secs);
        } else {
            return String.format("%ds", secs);
        }
    }
}
