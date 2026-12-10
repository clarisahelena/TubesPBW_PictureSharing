package com.example.picture_sharing.model;

// data yang ditampilkan di halaman profil. hash password sengaja ga ikut.
// avatarPath = nama file di folder uploads/, null kalau user belum punya foto profil.
public record ProfileView(long id, String username, String fullName, String role,
        String avatarPath, String joinedAt, long totalPictures) {
}
