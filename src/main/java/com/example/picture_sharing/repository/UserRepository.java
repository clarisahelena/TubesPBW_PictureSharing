package com.example.picture_sharing.repository;

import com.example.picture_sharing.model.AppUser;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public Optional<AppUser> findByUsername(String username) {
        return jdbc.query(
            "SELECT id, username, full_name, password_hash, role FROM users WHERE username = ?",
            this::mapRow, username)
            .stream()
            .findFirst();
    }

    public void save(String username, String fullName, String passwordHash) {
        jdbc.update(
            "INSERT INTO users (username, full_name, password_hash, role) VALUES (?, ?, ?, 'USER')",
            username, fullName, passwordHash);
    }

    // ini buat ngubah satu baris hasil sql nanti jadi objek si AppUser
    private AppUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new AppUser(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("full_name"),
            rs.getString("password_hash"),
            rs.getString("role"));
    }
}