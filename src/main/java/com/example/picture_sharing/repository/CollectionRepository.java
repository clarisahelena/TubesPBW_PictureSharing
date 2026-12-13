
package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Repository untuk menjalankan query database.
@Repository
public class CollectionRepository {

    private final JdbcTemplate jdbc;

    public CollectionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Mengambil daftar koleksi user beserta jumlah foto dan cover.
    public List<CollectionSummary> findByUser(String userId) {
        var rows = jdbc.queryForList(
            "SELECT c.id, c.name, "
          + "(SELECT COUNT(*) FROM collection_pictures cp WHERE cp.collection_id = c.id) AS total, "
          + "(SELECT p.image_path FROM collection_pictures cp JOIN pictures p ON p.id = cp.picture_id "
          + " WHERE cp.collection_id = c.id ORDER BY cp.added_at DESC, cp.picture_id DESC LIMIT 1) AS cover "
          + "FROM collections c WHERE CAST(c.user_id AS VARCHAR) = ? ORDER BY c.created_at, c.id", userId);

        List<CollectionSummary> result = new ArrayList<>();
        for (var row : rows) {
            String cover = (String) row.get("cover");
            result.add(new CollectionSummary(
                row.get("id").toString(),
                (String) row.get("name"),
                ((Number) row.get("total")).longValue(),
                cover == null ? null : "/uploads/" + cover));
        }
        return result;
    }

    // Mengecek apakah nama koleksi sudah digunakan user.
    public boolean existsName(String userId, String name) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM collections " + "WHERE CAST(user_id AS VARCHAR) = ? AND LOWER(name) = LOWER(?)",
            Integer.class, userId, name);
        return count != null && count > 0;
    }

    // Menyimpan koleksi baru dan mengembalikan ID-nya.
    public String insert(String userId, String name) {
        return jdbc.queryForObject(
            "INSERT INTO collections (user_id, name) VALUES (CAST(? AS BIGINT), ?) RETURNING id",
            String.class, userId, name);
    }

    // Mengecek apakah koleksi milik user.
    public boolean isOwner(String userId, String collectionId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM collections " + "WHERE CAST(id AS VARCHAR) = ? AND CAST(user_id AS VARCHAR) = ?",
            Integer.class, collectionId, userId);
        return count != null && count > 0;
    }

    // Menghapus koleksi beserta data foto di dalamnya.
    public void delete(String collectionId) {
        jdbc.update("DELETE FROM collections WHERE CAST(id AS VARCHAR) = ?", collectionId);
    }

    // Mengambil daftar foto dalam koleksi.
    public List<CollectionPicture> findPictures(String collectionId) {
        var rows = jdbc.queryForList(
            "SELECT p.id, p.title, p.image_path FROM collection_pictures cp "
          + "JOIN pictures p ON p.id = cp.picture_id "
          + "WHERE CAST(cp.collection_id AS VARCHAR) = ? "
          + "ORDER BY cp.added_at DESC, p.id DESC", collectionId);

        List<CollectionPicture> result = new ArrayList<>();
        for (var row : rows) {
            result.add(new CollectionPicture(
                row.get("id").toString(),
                (String) row.get("title"),
                "/uploads/" + row.get("image_path")));
        }
        return result;
    }

    // Mengecek koleksi tempat foto disimpan.
    public String findCollectionNameOfPicture(String userId, String pictureId) {
        var rows = jdbc.queryForList(
            "SELECT c.name FROM collection_pictures cp "
          + "JOIN collections c ON c.id = cp.collection_id "
          + "WHERE CAST(cp.user_id AS VARCHAR) = ? AND CAST(cp.picture_id AS VARCHAR) = ?", userId, pictureId);
        if (rows.isEmpty()) {
            return null;
        }
        return (String) rows.get(0).get("name");
    }

    // Menambahkan foto ke koleksi.
    public void addPicture(String userId, String collectionId, String pictureId) {
        jdbc.update(
            "INSERT INTO collection_pictures (user_id, collection_id, picture_id) "
          + "VALUES (CAST(? AS BIGINT), CAST(? AS BIGINT), CAST(? AS BIGINT)) ON CONFLICT DO NOTHING", userId, collectionId, pictureId);
    }

    // Menghapus foto dari koleksi tanpa menghapus foto aslinya.
    public int removePicture(String collectionId, String pictureId) {
        return jdbc.update(
            "DELETE FROM collection_pictures " + "WHERE CAST(collection_id AS VARCHAR) = ? AND CAST(picture_id AS VARCHAR) = ?", collectionId, pictureId);
    }
}
