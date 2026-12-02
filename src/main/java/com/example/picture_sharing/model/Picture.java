package com.example.picture_sharing.model;

public class Picture {
    private String id;
    private String userId;
    private String imagePath;      
    private String description;
    private String createdAt;
    private String updatedAt;

    public Picture(String id, String userId, String imagePath, String description, String createdAt, String updatedAt) {
        this.id = id;
        this.userId = userId;
        this.imagePath = imagePath;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getDescription() {
        return description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

}