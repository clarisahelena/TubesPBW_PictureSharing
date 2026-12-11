package com.example.picture_sharing.model;

import java.util.ArrayList;
import java.util.List;

// Membungkus parameter pencarian gallery.
public class GalleryQuery {
    private String q;
    private List<String> tagIds;
    private String userId;   // null = semua user, terisi = hanya gambar milik user itu (My Pictures)
    private int page;
    private int size;

    // constructor lama tetap ada supaya kode lain tidak rusak
    public GalleryQuery(String q, List<String> tagIds, int page, int size) {
        this(q, tagIds, null, page, size);
    }

    public GalleryQuery(String q, List<String> tagIds, String userId, int page, int size) {
        this.q = q;
        this.tagIds = (tagIds == null) ? new ArrayList<>() : tagIds;
        this.userId = userId;
        this.page = Math.max(page, 1);   // page 0 / negatif -> 1 (mencegah OFFSET negatif)
        this.size = Math.max(size, 1);
    }

    public String getQ() {
        return q;
    }

    public List<String> getTagIds() {
        return tagIds;
    }

    public String getUserId() {
        return userId;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    private boolean favoritesOnly;   // true = tampilkan gambar yang difavoritkan userId

    public boolean isFavoritesOnly() {
        return favoritesOnly;
    }

    public void setFavoritesOnly(boolean favoritesOnly) {
        this.favoritesOnly = favoritesOnly;
    }
}