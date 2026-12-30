package com.uthm.tasktrack;

import java.util.ArrayList;
import java.util.List;

public class TaskItem {
    private String id;
    private String title;
    private String description;
    private String courseTag;
    private String priority; // High, Medium, Low
    private long dueDateMillis;
    private boolean completed;
    private List<ChecklistItem> checklist;

    public TaskItem() {
        this.checklist = new ArrayList<>();
    }

    public TaskItem(String id, String title, String description, String courseTag,
                    String priority, long dueDateMillis, boolean completed,
                    List<ChecklistItem> checklist) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.courseTag = courseTag;
        this.priority = priority;
        this.dueDateMillis = dueDateMillis;
        this.completed = completed;
        this.checklist = checklist != null ? checklist : new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCourseTag() { return courseTag; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public long getDueDateMillis() { return dueDateMillis; }
    public void setDueDateMillis(long dueDateMillis) { this.dueDateMillis = dueDateMillis; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public List<ChecklistItem> getChecklist() { return checklist; }
    public void setChecklist(List<ChecklistItem> checklist) { this.checklist = checklist; }
}
