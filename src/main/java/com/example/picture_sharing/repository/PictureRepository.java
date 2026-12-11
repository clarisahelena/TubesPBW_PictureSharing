package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PictureRepository {

    private final JdbcTemplate jdbc;

    public PictureRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String VIEW_SQL =
        "SELECT p.id, p.user_id, p.image_path, p.title, p.description, p.created_at, u.username "
      + "FROM pictures p JOIN users u ON u.id = p.user_id";

    //tambah / ubah / hapus

    public String insert(String userId, String imagePath, String title, String description) {
        return jdbc.queryForObject(
            "INSERT INTO pictures (user_id, image_path, title, description) "
          + "VALUES (CAST(? AS BIGINT), ?, ?, ?) RETURNING id",
            String.class, userId, imagePath, title, description);
    }

    public void update(String id, String imagePath, String title, String description) {
        jdbc.update(
            "UPDATE pictures SET image_path = ?, title = ?, description = ?, updated_at = NOW() "
          + "WHERE CAST(id AS VARCHAR) = ?",
            imagePath, title, description, id);
    }

    public void delete(String id) {
        jdbc.update("DELETE FROM pictures WHERE CAST(id AS VARCHAR) = ?", id);
    }

    // Mengembalikan null kalau tidak ditemukan.
    public Picture findById(String id) {
        var rows = jdbc.queryForList(
            "SELECT id, user_id, image_path, title, description, created_at, updated_at "
          + "FROM pictures WHERE CAST(id AS VARCHAR) = ?", id);
        if (rows.isEmpty()) {
            return null;
        }
        var row = rows.get(0);
        return new Picture(
            row.get("id").toString(),
            row.get("user_id").toString(),
            (String) row.get("image_path"),
            (String) row.get("title"),
            (String) row.get("description"),
            cutTime(row.get("created_at")),
            cutTime(row.get("updated_at")));
    }

    // Mengembalikan null kalau tidak ditemukan.
    public PictureView findViewById(String id) {
        var rows = jdbc.queryForList(VIEW_SQL + " WHERE CAST(p.id AS VARCHAR) = ?", id);
        if (rows.isEmpty()) {
            return null;
        }
        return toView(rows.get(0));
    }

    //gallery: cari + hitung

    public List<PictureView> search(GalleryQuery query) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(query, args);

        args.add(query.getSize());                              // LIMIT
        args.add((query.getPage() - 1) * query.getSize());      // OFFSET

        var rows = jdbc.queryForList(
            VIEW_SQL + where + " ORDER BY p.created_at DESC, p.id DESC LIMIT ? OFFSET ?",
            args.toArray());

        List<PictureView> result = new ArrayList<>();
        for (var row : rows) {
            result.add(toView(row));
        }
        return result;
    }

    public long count(GalleryQuery query) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(query, args);
        Long total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM pictures p JOIN users u ON u.id = p.user_id" + where,
            Long.class, args.toArray());
        if (total == null) {
            return 0;
        }
        return total;
    }

    // Menyusun WHERE dari kata kunci dan tag. Nilai untuk tanda "?" dimasukkan ke args
    // sesuai urutan, jadi tidak ada nilai yang ditempel langsung ke SQL (aman dari SQL injection).
    private String buildWhere(GalleryQuery query, List<Object> args) {
        String where = " WHERE 1 = 1";

        String q = query.getQ();
        if (q != null && !q.isBlank()) {
            where += " AND (LOWER(p.description) LIKE ? OR LOWER(p.title) LIKE ?)";
            String pattern = "%" + q.trim().toLowerCase() + "%";
            args.add(pattern);
            args.add(pattern);
        }

        // khusus halaman My Pictures: gambar milik user, atau gambar yang difavoritkan user
        if (query.getUserId() != null) {
            if (query.isFavoritesOnly()) {
                where += " AND p.id IN (SELECT picture_id FROM favorites"
                       + " WHERE CAST(user_id AS VARCHAR) = ?)";
            } else {
                where += " AND CAST(p.user_id AS VARCHAR) = ?";
            }
            args.add(query.getUserId());
        }

        // buang tag kembar (tags=1&tags=1), kalau tidak hitungannya tidak pernah cocok
        List<String> tagIds = new ArrayList<>();
        for (String tagId : query.getTagIds()) {
            if (!tagIds.contains(tagId)) {
                tagIds.add(tagId);
            }
        }

        if (!tagIds.isEmpty()) {
            // buat "?,?,?" sebanyak jumlah tag
            String marks = "";
            for (int i = 0; i < tagIds.size(); i++) {
                if (i > 0) {
                    marks += ",";
                }
                marks += "?";
            }
            // AND: gambar harus punya SEMUA tag yang dipilih.
            // Cara kerja: ambil baris picture_tags yang tag-nya termasuk pilihan,
            // kelompokkan per gambar, lalu hanya ambil gambar yang jumlah tag-nya = jumlah pilihan.
            where += " AND p.id IN (SELECT picture_id FROM picture_tags"
                   + " WHERE CAST(tag_id AS VARCHAR) IN (" + marks + ")"
                   + " GROUP BY picture_id HAVING COUNT(DISTINCT tag_id) = ?)";
            args.addAll(tagIds);
            args.add(tagIds.size());
        }
        return where;
    }

    // Mengubah satu baris hasil query menjadi PictureView (termasuk tag-nya).
    private PictureView toView(Map<String, Object> row) {
        String id = row.get("id").toString();
        return new PictureView(
            id,
            row.get("user_id").toString(),
            (String) row.get("image_path"),
            (String) row.get("title"),
            (String) row.get("description"),
            (String) row.get("username"),
            cutTime(row.get("created_at")),
            findTagsByPictureId(id));
    }

    // "2026-11-28 10:15:30.123456" -> "2026-11-28 10:15"
    private String cutTime(Object time) {
        String text = time.toString();
        if (text.length() > 16) {
            return text.substring(0, 16);
        }
        return text;
    }

    // ---------- tag ----------

    public List<Tag> findTagsByPictureId(String pictureId) {
        var rows = jdbc.queryForList(
            "SELECT t.id, t.name FROM tags t "
          + "JOIN picture_tags pt ON pt.tag_id = t.id "
          + "WHERE CAST(pt.picture_id AS VARCHAR) = ? ORDER BY t.name", pictureId);
        return toTags(rows);
    }

    private List<Tag> toTags(List<Map<String, Object>> rows) {
        List<Tag> tags = new ArrayList<>();
        for (var row : rows) {
            tags.add(new Tag(row.get("id").toString(), (String) row.get("name")));
        }
        return tags;
    }

    public void saveTags(String pictureId, List<String> tagIds) {
        jdbc.update("DELETE FROM picture_tags WHERE CAST(picture_id AS VARCHAR) = ?", pictureId);
        if (tagIds == null) {
            return;
        }
        for (String tagId : tagIds) {
            jdbc.update(
                "INSERT INTO picture_tags (picture_id, tag_id) "
              + "SELECT CAST(? AS BIGINT), t.id FROM tags t WHERE CAST(t.id AS VARCHAR) = ? "
              + "ON CONFLICT DO NOTHING",
                pictureId, tagId);
        }
    }
    
}