package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.AppUser;
import com.example.picture_sharing.model.UserSummary;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // buat register dan login

    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public Optional<AppUser> findByUsername(String username) {
        return jdbc.query(
                "SELECT id, username, full_name, password_hash, role FROM users WHERE username = ?",
                this::mapAppUser, username)
                .stream()
                .findFirst();
    }

    public void save(String username, String fullName, String passwordHash) {
        jdbc.update(
                "INSERT INTO users (username, full_name, password_hash, role) VALUES (?, ?, ?, 'USER')",
                username, fullName, passwordHash);
    }

    // buat halaman admin

    public Optional<AppUser> findById(long id) {
        return jdbc.query(
                "SELECT id, username, full_name, password_hash, role FROM users WHERE id = ?",
                this::mapAppUser, id)
                .stream()
                .findFirst();
    }

    // sort sama arah udah dicek di service (cuma kolom dan ASC/DESC yang diterima)
    public List<UserSummary> findPage(String keyword, String sortColumn, String direction, int limit, int offset) {
        String sql = "SELECT id, username, full_name, role FROM users "
                + "WHERE LOWER(username) LIKE ? OR LOWER(full_name) LIKE ? "
                + "ORDER BY " + sortColumn + " " + direction + ", id " + direction
                + " LIMIT ? OFFSET ?";
        String like = toLikePattern(keyword);
        return jdbc.query(sql, this::mapSummary, like, like, limit, offset);
    }

    public long countSearch(String keyword) {
        String like = toLikePattern(keyword);
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) LIKE ? OR LOWER(full_name) LIKE ?",
                Long.class, like, like);
        return total == null ? 0 : total;
    }

    public int deleteById(long id) {
        // gambar sama picture_tags punya user ini ikut kehapus (ON DELETE CASCADE)
        return jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    // nama file gambar punya user, dipake buat ngehapus file dari folder uploads/.
    // ditaro di sini biar PictureRepository punya anna ga usah diubah
    public List<String> findImagePathsByUserId(long userId) {
        return jdbc.queryForList(
                "SELECT image_path FROM pictures WHERE user_id = ?", String.class, userId);
    }

    // helper

    private String toLikePattern(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return "%" + k + "%";
    }

    private AppUser mapAppUser(ResultSet rs, int rowNum) throws SQLException {
        return new AppUser(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("password_hash"),
                rs.getString("role"));
    }

    private UserSummary mapSummary(ResultSet rs, int rowNum) throws SQLException {
        return new UserSummary(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("role"));
    }
}