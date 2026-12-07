package com.example.picture_sharing.model;

// data user buat halaman admin. hash password sengaja ga ikut
public record UserSummary(long id, String username, String fullName, String role) {
}