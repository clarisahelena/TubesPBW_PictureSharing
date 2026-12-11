package com.example.picture_sharing.service;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.repository.PictureRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Logika bisnis gambar.
// @Transactional: gambar dan tag tersimpan bersamaan, atau dibatalkan bersamaan.
//
// Cara melaporkan masalah (tanpa import exception khusus):
//   - file tidak valid          -> IllegalArgumentException (pesan untuk ditampilkan di form)
//   - gambar tidak ada/bukan milik user -> edit() dan delete() mengembalikan false
//   - gambar tidak ditemukan    -> getDetail() mengembalikan null

@Service
@Transactional
public class PictureService {

    private final PictureRepository repo;
    private final FileStorageService storage;
    private final TagService tagService;

    public PictureService(PictureRepository repo, FileStorageService storage, TagService tagService) {
        this.repo = repo;
        this.storage = storage;
        this.tagService = tagService;
    }


    @Transactional(readOnly = true)
    public PageResult<PictureView> getGallery(GalleryQuery query) {
        List<PictureView> items = repo.search(query);
        long total = repo.count(query);
        return new PageResult<>(items, query.getPage(), query.getSize(), total);
    }
    
    @Transactional(readOnly = true)
    public PictureView getDetail(String id) {
        return repo.findViewById(id);   // null kalau tidak ada
    }

    @Transactional(readOnly = true)
    public List<Tag> getAllTags() {
        return tagService.findAll();
    }

    // Mengembalikan id gambar yang baru.
    public String upload(String userId, PictureForm form) {
        String filename = storage.save(form.getFile());   // simpan file dulu (menolak file tidak valid)
        try {
            String id = repo.insert(userId, filename, form.getTitle().trim(), form.getDescription().trim());
            repo.saveTags(id, tagService.resolveNames(form.getTagNames()));
            return id;
        } catch (RuntimeException e) {
            storage.delete(filename);   // database gagal -> buang file yang baru disimpan
            throw e;
        }
    }

    // true = berhasil, false = gambar tidak ada atau bukan milik userId.
    public boolean edit(String id, String userId, PictureForm form) {
        Picture old = repo.findById(id);
        if (old == null || !old.getUserId().equals(userId)) {
            return false;
        }

        String imagePath = old.getImagePath();
        boolean replaced = form.getFile() != null && !form.getFile().isEmpty();
        if (replaced) {
            imagePath = storage.save(form.getFile());
        }

        try {
            repo.update(id, imagePath, form.getTitle().trim(), form.getDescription().trim());
            repo.saveTags(id, tagService.resolveNames(form.getTagNames()));
        } catch (RuntimeException e) {
            if (replaced) {
                storage.delete(imagePath);   // database gagal -> buang file baru
            }
            throw e;
        }

        if (replaced) {
            storage.delete(old.getImagePath());   // database sukses -> baru hapus file lama
        }
        return true;
    }

    // true = berhasil, false = gambar tidak ada atau bukan milik userId.
    public boolean delete(String id, String userId) {
        Picture picture = repo.findById(id);
        if (picture == null || !picture.getUserId().equals(userId)) {
            return false;
        }
        repo.delete(id);
        storage.delete(picture.getImagePath());   // database sukses -> hapus file
        return true;
    }

    
}