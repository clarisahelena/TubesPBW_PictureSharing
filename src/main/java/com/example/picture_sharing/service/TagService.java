package com.example.picture_sharing.service;

import com.example.picture_sharing.model.PageResult;
import com.example.picture_sharing.model.Tag;
import com.example.picture_sharing.model.TagStat;
import com.example.picture_sharing.repository.TagRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TagService {

    private static final int PAGE_SIZE = 10;
    private static final int MAX_NAME_LENGTH = 50; // ini sesuai VARCHAR(50) di schema.sql

    private final TagRepository repo;

    public TagService(TagRepository repo) {
        this.repo = repo;
    }

    // dipake anna buat form upload dan filter gallery
    public List<Tag> findAll() {
        return repo.findAll();
    }

    // Mengubah nama tag yang diketik pengguna menjadi daftar id.
    // Tag yang belum ada dibuat otomatis. Duplikat (tanpa membedakan huruf
    // besar/kecil) digabung.
    @Transactional
    public List<String> resolveNames(List<String> rawNames) {
        List<String> ids = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();

        if (rawNames == null) {
            return ids;
        }

        for (String raw : rawNames) {
            String name = raw == null ? "" : raw.trim().replaceFirst("^#+", "").trim().toLowerCase();
            if (name.isEmpty() || !seen.add(name)) {
                continue;
            }
            if (name.length() > MAX_NAME_LENGTH) {
                throw new IllegalArgumentException("Tag name must be at most 50 characters.");
            }

            String id = repo.findIdByNameIgnoreCase(name);
            if (id == null) {
                repo.insertIfAbsent(name);
                id = repo.findIdByNameIgnoreCase(name);
            }
            ids.add(id);
        }

        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Add at least one tag.");
        }
        return ids;
    }

    // ini buat halaman admin: cari, urutkan, dan paginasi
    public PageResult<Tag> search(String keyword, String order, int page) {
        // cuma dua nilai yang diterima. nilai lain otomatis menjadi ASC
        String direction = "desc".equalsIgnoreCase(order) ? "DESC" : "ASC";
        int safePage = Math.max(page, 1);
        int offset = (safePage - 1) * PAGE_SIZE;

        long total = repo.countSearch(keyword);
        List<Tag> items = repo.findPage(keyword, direction, PAGE_SIZE, offset);
        return new PageResult<>(items, safePage, PAGE_SIZE, total);
    }

    // ini nambah tag baru. nama harus unik, tanpa membedakan huruf besar dan kecil
    @Transactional
    public void create(String rawName) {
        String name = rawName == null ? "" : rawName.trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tag name is required.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Tag name must be at most 50 characters.");
        }
        if (repo.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Tag already exists.");
        }

        try {
            repo.insert(name);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Tag already exists.");
        }
    }

    @Transactional
    public void delete(String rawId) {
        long id;
        try {
            id = Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tag not found.");
        }

        if (repo.deleteById(id) == 0) {
            throw new IllegalArgumentException("Tag not found.");
        }
    }

    public List<TagStat> getStats() {
        return repo.findUsageStats();
    }

    // tag milik user tertentu, buat filter di halaman My Pictures
    public List<Tag> findByUserId(long userId) {
        return repo.findByUserId(userId);
    }

    // tag dari gambar yang disimpan user, buat filter di tab Saved
    public List<Tag> findByFavoriteUserId(long userId) {
        return repo.findByFavoriteUserId(userId);
    }
}