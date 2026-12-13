package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.Tag;
import com.example.picture_sharing.model.TagStat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TagRepository {

    private final JdbcTemplate jdbc;

    public TagRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ini buat semua tag, buat dropdown/checkbox di form upload dan filter gallery
    public List<Tag> findAll() {
        return toTags(jdbc.queryForList("SELECT id, name FROM tags ORDER BY name"));
    }

    // tag yang namanya ada keyword, diurutkan dan dipecah per halaman.
    // order cuma boleh "ASC" atau "DESC"
    public List<Tag> findPage(String keyword, String order, int limit, int offset) {
        String sql = "SELECT id, name FROM tags WHERE LOWER(name) LIKE ? "
                + "ORDER BY name " + order + " LIMIT ? OFFSET ?";
        return toTags(jdbc.queryForList(sql, toLikePattern(keyword), limit, offset));
    }

    // jumlah tag yang cocok dengan keyword, buat ngitung total halaman
    public long countSearch(String keyword) {
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tags WHERE LOWER(name) LIKE ?", Long.class, toLikePattern(keyword));
        return total == null ? 0 : total;
    }

    public boolean existsByNameIgnoreCase(String name) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tags WHERE LOWER(name) = LOWER(?)", Integer.class, name);
        return count != null && count > 0;
    }

    // Mengembalikan id tag (String) atau null kalau belum ada.
    public String findIdByNameIgnoreCase(String name) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id FROM tags WHERE LOWER(name) = LOWER(?)", name);
        return rows.isEmpty() ? null : rows.get(0).get("id").toString();
    }

    // Aman kalau dua pengguna membuat tag yang sama bersamaan (konflik diabaikan).
    public void insertIfAbsent(String name) {
        jdbc.update("INSERT INTO tags (name) VALUES (?) ON CONFLICT DO NOTHING", name);
    }

    public void insert(String name) {
        jdbc.update("INSERT INTO tags (name) VALUES (?)", name);
    }

    public int deleteById(long id) {
        // cuma ngehapus tag. baris di picture_tags juga ikut kehapus (CASCADE), tapi
        // gambarnya engga
        return jdbc.update("DELETE FROM tags WHERE id = ?", id);
    }

    // ini jumlah pemakaian tiap tag. LEFT JOIN supaya tag yang belum dipakai tetep
    // muncul dengan angka 0
    public List<TagStat> findUsageStats() {
        return jdbc.query(
                "SELECT t.name, COUNT(pt.picture_id) AS total "
                        + "FROM tags t LEFT JOIN picture_tags pt ON pt.tag_id = t.id "
                        + "GROUP BY t.id, t.name ORDER BY total DESC, t.name",
                (rs, rowNum) -> new TagStat(rs.getString("name"), rs.getLong("total")));
    }

    // ganti keyword jadi pola LIKE, contoh "sun" menjadi "%sun%"
    private String toLikePattern(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return "%" + k + "%";
    }

    // ganti baris hasil query jadi objek Tag (id dibuat String)
    private List<Tag> toTags(List<Map<String, Object>> rows) {
        List<Tag> tags = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            tags.add(new Tag(row.get("id").toString(), (String) row.get("name")));
        }
        return tags;
    }

    // tag yang dipakai minimal satu gambar milik user ini. dipakai buat chip filter
    // di My Pictures
    public List<Tag> findByUserId(long userId) {
        return toTags(jdbc.queryForList(
                "SELECT DISTINCT t.id, t.name "
                        + "FROM tags t "
                        + "JOIN picture_tags pt ON pt.tag_id = t.id "
                        + "JOIN pictures p ON p.id = pt.picture_id "
                        + "WHERE p.user_id = ? "
                        + "ORDER BY t.name",
                userId));
    }

    // tag yang dipakai gambar-gambar yang disimpan (favorite) user ini.
    // dipakai buat chip filter di tab Saved, biar ga nampilin semua tag sistem.
    public List<Tag> findByFavoriteUserId(long userId) {
        return toTags(jdbc.queryForList(
                "SELECT DISTINCT t.id, t.name "
                        + "FROM tags t "
                        + "JOIN picture_tags pt ON pt.tag_id = t.id "
                        + "JOIN favorites f ON f.picture_id = pt.picture_id "
                        + "WHERE f.user_id = ? "
                        + "ORDER BY t.name",
                userId));
    }
}