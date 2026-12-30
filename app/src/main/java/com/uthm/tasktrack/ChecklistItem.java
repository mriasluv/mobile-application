package com.uthm.tasktrack;

public class ChecklistItem {
    private String text;
    private boolean completed;

    public ChecklistItem() {
        // Diperlukan untuk Firebase Realtime Database deserialization
    }

    public ChecklistItem(String text, boolean completed) {
        this.text = text;
        this.completed = completed;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
