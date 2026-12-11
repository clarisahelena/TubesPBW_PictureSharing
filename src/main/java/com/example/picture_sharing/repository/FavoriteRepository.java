package com.example.picture_sharing.repository;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FavoriteRepository {

    private final JdbcTemplate jdbc;

    public FavoriteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean exists(String userId, String pictureId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM favorites "
              + "WHERE user_id = CAST(? AS BIGINT) AND picture_id = CAST(? AS BIGINT)",
                Integer.class, userId, pictureId);
        return count != null && count > 0;
    }

    public void add(String userId, String pictureId) {
        jdbc.update(
                "INSERT INTO favorites (user_id, picture_id) "
              + "VALUES (CAST(? AS BIGINT), CAST(? AS BIGINT)) ON CONFLICT DO NOTHING",
                userId, pictureId);
    }

    public void remove(String userId, String pictureId) {
        jdbc.update(
                "DELETE FROM favorites "
              + "WHERE user_id = CAST(? AS BIGINT) AND picture_id = CAST(? AS BIGINT)",
                userId, pictureId);
    }

    // id gambar yang difavoritkan user, dipakai untuk mengisi ikon hati
    public List<String> findPictureIdsByUser(String userId) {
        return jdbc.queryForList(
                "SELECT CAST(picture_id AS VARCHAR) FROM favorites WHERE user_id = CAST(? AS BIGINT)",
                String.class, userId);
    }
}