
package com.example.picture_sharing.service;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.repository.CollectionRepository;
import com.example.picture_sharing.repository.PictureRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Service untuk mengatur validasi dan logika bisnis koleksi.
@Service
@Transactional
public class CollectionService {

    //Batas maksimal panjang nama koleksi.
    private static final int MAX_NAME = 50;

    private final CollectionRepository repo;
    private final PictureRepository pictureRepo;

    public CollectionService(CollectionRepository repo, PictureRepository pictureRepo) {
        this.repo = repo;
        this.pictureRepo = pictureRepo;
    }

    //mengambil daftar koleksi user.
    @Transactional(readOnly = true)
    public List<CollectionSummary> list(String userId) {
        return repo.findByUser(userId);
    }

    //membuat koleksi baru setelah validasi.
    public String create(String userId, String name) {
        String clean = (name == null) ? "" : name.trim();

        //nama koleksi wajib diisi.
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Collection name is required.");
        }

        //nama maksimal 50 karakter.
        if (clean.length() > MAX_NAME) {
            throw new IllegalArgumentException("Collection name must be 50 characters or fewer.");
        }

        //nama koleksi tidak boleh duplikat.
        if (repo.existsName(userId, clean)) {
            throw new IllegalArgumentException("Collection already exists.");
        }

        return repo.insert(userId, clean);
    }

    //hapus koleksi jika milik user.
    public boolean delete(String userId, String collectionId) {
        if (!repo.isOwner(userId, collectionId)) {
            return false;
        }

        repo.delete(collectionId);
        return true;
    }

    // Mengambil foto dalam koleksi milik user.
    @Transactional(readOnly = true)
    public List<CollectionPicture> getPictures(String userId, String collectionId) {
        if (!repo.isOwner(userId, collectionId)) {
            return null;
        }

        return repo.findPictures(collectionId);
    }

    // Menambahkan foto ke koleksi setelah validasi.
    public void addPicture(String userId, String collectionId, String pictureId) {

        // Memastikan koleksi milik user.
        if (!repo.isOwner(userId, collectionId)) {
            throw new IllegalArgumentException("Collection not found.");
        }

        // Memastikan foto tersedia.
        if (pictureRepo.findById(pictureId) == null) {
            throw new IllegalArgumentException("Picture not found.");
        }

        // Memastikan foto belum tersimpan di koleksi lain.
        String existing = repo.findCollectionNameOfPicture(userId, pictureId);
        if (existing != null) {
            throw new IllegalArgumentException("This photo is already in " + existing + ".");
        }

        repo.addPicture(userId, collectionId, pictureId);
    }

    // Menghapus foto dari koleksi.
    public boolean removePicture(String userId, String collectionId, String pictureId) {
        if (!repo.isOwner(userId, collectionId)) {
            return false;
        }

        return repo.removePicture(collectionId, pictureId) > 0;
    }

    // Mengecek koleksi tempat foto disimpan.
    @Transactional(readOnly = true)
    public String findCollectionNameOfPicture(String userId, String pictureId) {
        return repo.findCollectionNameOfPicture(userId, pictureId);
    }
}
