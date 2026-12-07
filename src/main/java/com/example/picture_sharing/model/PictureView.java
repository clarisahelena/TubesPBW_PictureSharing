package com.example.picture_sharing.model;

import java.util.List;

public class PictureView {
    private String id;
    private String userId;
    private String imagePath;
    private String title;
    private String description;
    private String username;
    private String createdAt;
    private List<Tag> tags;

    public PictureView(String id, String userId, String imagePath, String title, String description, String username, String createdAt, List<Tag> tags) {
        this.id = id;
        this.userId = userId;
        this.imagePath = imagePath;
        this.title = title;
        this.description = description;
        this.username = username;
        this.createdAt = createdAt;
        this.tags = tags;
    }

    public String getId() {
        return id;
    }
    public String getUserId() {
        return userId;
    }
    public String getImagePath() {
        return imagePath;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getUsername() {
        return username;
    }
    public String getCreatedAt() {
        return createdAt;
    }
    public List<Tag> getTags() {
        return tags;
    }
    
}