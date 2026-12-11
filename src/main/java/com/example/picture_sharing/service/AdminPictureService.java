package com.example.picture_sharing.service;

import com.example.picture_sharing.repository.AdminPictureRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class AdminPictureService {

    private final AdminPictureRepository repo;
    private final FileStorageService fileStorage;

    public AdminPictureService(AdminPictureRepository repo, FileStorageService fileStorage) {
        this.repo = repo;
        this.fileStorage = fileStorage;
    }

    // admin boleh hapus gambar siapa aja, tanpa ngecek pemiliknya.
    // return false kalau gambarnya ga ada.
    public boolean deletePicture(long id) {
        Optional<String> imagePath = repo.findImagePathById(id);
        if (imagePath.isEmpty()) {
            return false;
        }

        // urutannya sama kayak hapus user: baris database dulu, baru file-nya
        repo.deleteById(id);
        fileStorage.delete(imagePath.get());
        return true;
    }
}