package com.example.picture_sharing.repository;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminPictureRepository {

    private final JdbcTemplate jdbc;

    public AdminPictureRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ambil nama file gambar, dibutuhkan buat hapus file di folder uploads/
    public Optional<String> findImagePathById(long id) {
        return jdbc.query(
                "SELECT image_path FROM pictures WHERE id = ?",
                (rs, rowNum) -> rs.getString("image_path"),
                id)
                .stream()
                .findFirst();
    }

    // hapus baris gambar. picture_tags ikut kehapus otomatis (ON DELETE CASCADE)
    public int deleteById(long id) {
        return jdbc.update("DELETE FROM pictures WHERE id = ?", id);
    }
}