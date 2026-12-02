package com.example.picture_sharing.model;

public record AppUser(Long id, String username, String fullName, String passwordHash, String role) {
}