package com.uthm.tasktrack;

public class NoteItem {
    private String id;
    private String content;
    private String courseTag;
    private long createdAt;

    public NoteItem() {}

    public NoteItem(String id, String content, String courseTag, long createdAt) {
        this.id = id;
        this.content = content;
        this.courseTag = courseTag;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCourseTag() { return courseTag; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
