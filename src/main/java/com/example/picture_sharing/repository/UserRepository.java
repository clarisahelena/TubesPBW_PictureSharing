package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.AppUser;
import com.example.picture_sharing.model.ProfileView;
import com.example.picture_sharing.model.UploadStat;
import com.example.picture_sharing.model.UserSummary;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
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

    // ===== buat halaman profil =====

    private static final DateTimeFormatter JOIN_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"));

    // satu query: data user + jumlah gambar yang diunggahnya
    public Optional<ProfileView> findProfileByUsername(String username) {
        return jdbc.query(
                "SELECT u.id, u.username, u.full_name, u.role, u.avatar_path, u.created_at, "
                        + "(SELECT COUNT(*) FROM pictures p WHERE p.user_id = u.id) AS total_pictures "
                        + "FROM users u WHERE u.username = ?",
                this::mapProfile, username)
                .stream()
                .findFirst();
    }

    public void updateFullName(String username, String fullName) {
        jdbc.update("UPDATE users SET full_name = ? WHERE username = ?", fullName, username);
    }

    public void updatePasswordHash(String username, String passwordHash) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE username = ?", passwordHash, username);
    }

    // null kalau user belum punya foto profil
    public String findAvatarPath(String username) {
        List<String> rows = jdbc.queryForList(
                "SELECT avatar_path FROM users WHERE username = ?", String.class, username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    // dipakai UserService.deleteUser supaya file foto profil ikut terhapus dari disk
    public String findAvatarPathById(long id) {
        List<String> rows = jdbc.queryForList(
                "SELECT avatar_path FROM users WHERE id = ?", String.class, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    // avatarPath boleh null (= hapus foto profil)
    public void updateAvatarPath(String username, String avatarPath) {
        jdbc.update("UPDATE users SET avatar_path = ? WHERE username = ?", avatarPath, username);
    }

    // jumlah upload per bulan, 6 bulan terakhir (termasuk bulan ini).
    // generate_series bikin 6 baris bulan, LEFT JOIN supaya bulan tanpa upload tetap muncul dengan nilai 0
    public List<UploadStat> findMonthlyUploads(long userId) {
        return jdbc.query(
                "SELECT to_char(m.month, 'Mon YYYY') AS label, COUNT(p.id) AS total "
                        + "FROM generate_series("
                        + "date_trunc('month', LOCALTIMESTAMP) - INTERVAL '5 months', "
                        + "date_trunc('month', LOCALTIMESTAMP), INTERVAL '1 month') AS m(month) "
                        + "LEFT JOIN pictures p ON p.user_id = ? "
                        + "AND date_trunc('month', p.created_at) = m.month "
                        + "GROUP BY m.month ORDER BY m.month",
                (rs, rowNum) -> new UploadStat(rs.getString("label"), rs.getLong("total")),
                userId);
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

    private ProfileView mapProfile(ResultSet rs, int rowNum) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        return new ProfileView(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("role"),
                rs.getString("avatar_path"),
                created.toLocalDateTime().format(JOIN_DATE),
                rs.getLong("total_pictures"));
    }

    private UserSummary mapSummary(ResultSet rs, int rowNum) throws SQLException {
        return new UserSummary(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("role"));
    }
}