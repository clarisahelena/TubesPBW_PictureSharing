package com.example.picture_sharing.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.picture_sharing.repository.FavoriteRepository;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    // sudah favorit -> hapus, belum -> tambah. Mengembalikan status terbaru.
    public boolean toggle(String userId, String pictureId) {
        if (favoriteRepository.exists(userId, pictureId)) {
            favoriteRepository.remove(userId, pictureId);
            return false;
        }
        favoriteRepository.add(userId, pictureId);
        return true;
    }

    public List<String> getFavoriteIds(String userId) {
        return favoriteRepository.findPictureIdsByUser(userId);
    }

    // dipakai halaman detail: apakah gambar ini sudah difavoritkan user
    public boolean isFavorite(String userId, String pictureId) {
        return favoriteRepository.exists(userId, pictureId);
    }
}