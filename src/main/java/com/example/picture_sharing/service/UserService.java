package com.example.picture_sharing.service;

import com.example.picture_sharing.model.AppUser;
import com.example.picture_sharing.model.PageResult;
import com.example.picture_sharing.model.UserSummary;
import com.example.picture_sharing.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final int PAGE_SIZE = 10;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorage;

    public UserService(UserRepository userRepository,
                    PasswordEncoder passwordEncoder,
                    FileStorageService fileStorage) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorage = fileStorage;
    }

    // register

    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    public void register(String username, String fullName, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken, please choose another one.");
        }
        // password asli tuh ga disimpen, cuma hash-nya aja
        String hash = passwordEncoder.encode(rawPassword);
        userRepository.save(username, fullName, hash);
    }

    // admin: daftar user

    // sort cuma "username" atau "name" (nama lengkap). nilai lainnya dianggap "username".
    // order hanya "desc" atau "asc". nilai lain dianggap "asc".
    public PageResult<UserSummary> search(String keyword, String sort, String order, int page) {
        String column = "name".equalsIgnoreCase(sort) ? "full_name" : "username";
        String direction = "desc".equalsIgnoreCase(order) ? "DESC" : "ASC";
        int safePage = Math.max(page, 1);
        int offset = (safePage - 1) * PAGE_SIZE;

        long total = userRepository.countSearch(keyword);
        List<UserSummary> items = userRepository.findPage(keyword, column, direction, PAGE_SIZE, offset);
        return new PageResult<>(items, safePage, PAGE_SIZE, total);
    }

    // admin: hapus user

    public void deleteUser(long id, String currentUsername) {
        AppUser target = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (target.username().equals(currentUsername)) {
            throw new IllegalArgumentException("You cannot delete your own account.");
        }

        // 1. ambil nama file gambar punya user, sebelum datanya hilang
        List<String> files = userRepository.findImagePathsByUserId(id);
        String avatar = userRepository.findAvatarPathById(id);   // foto profil juga file di uploads/

        // 2. hapus user. baris pictures dan picture_tags ikut kehapus otomatis (CASCADE)
        userRepository.deleteById(id);

        // 3. hapus file dari disk. dilakuin abis database berhasil, supaya kalau gagal di langkah 2, ga ada file yang udah hilang tapi datanya masih ada.
        for (String file : files) {
            fileStorage.delete(file);
        }
        fileStorage.delete(avatar);   // delete() aman dipanggil dengan null
    }
}