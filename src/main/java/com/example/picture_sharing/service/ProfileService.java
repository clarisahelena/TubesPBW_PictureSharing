package com.example.picture_sharing.service;

import com.example.picture_sharing.model.AppUser;
import com.example.picture_sharing.model.ProfileView;
import com.example.picture_sharing.model.UploadStat;
import com.example.picture_sharing.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// Logika halaman profil: lihat profil, ganti nama, ganti password, ganti foto, statistik upload.
// Cara melaporkan error sama kayak service lain: IllegalArgumentException (pesannya buat user).
@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorage;

    public ProfileService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            FileStorageService fileStorage) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorage = fileStorage;
    }

    public ProfileView getProfile(String username) {
        return userRepository.findProfileByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    // jumlah upload 6 bulan terakhir (bulan tanpa upload = 0), buat grafik
    public List<UploadStat> getUploadStats(long userId) {
        return userRepository.findMonthlyUploads(userId);
    }

    public void updateFullName(String username, String fullName) {
        userRepository.updateFullName(username, fullName.trim());
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        // password lama harus benar. dicocokkan dengan hash, bukan dibandingkan sebagai teks
        if (!passwordEncoder.matches(currentPassword, user.passwordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (passwordEncoder.matches(newPassword, user.passwordHash())) {
            throw new IllegalArgumentException("New password must be different from the current password.");
        }
        userRepository.updatePasswordHash(username, passwordEncoder.encode(newPassword));
    }

    // ganti foto profil. validasi file (tipe, ukuran, isinya beneran gambar) sudah dikerjakan
    // FileStorageService.save(), jadi di sini tidak perlu dibuat ulang.
    public void updateAvatar(String username, MultipartFile file) {
        String newFile = fileStorage.save(file);           // melempar IllegalArgumentException kalau file jelek
        String oldFile = userRepository.findAvatarPath(username);
        try {
            userRepository.updateAvatarPath(username, newFile);
        } catch (RuntimeException e) {
            fileStorage.delete(newFile);                   // database gagal -> buang file baru
            throw e;
        }
        fileStorage.delete(oldFile);                       // database sukses -> baru hapus file lama
    }

    public void removeAvatar(String username) {
        String oldFile = userRepository.findAvatarPath(username);
        userRepository.updateAvatarPath(username, null);
        fileStorage.delete(oldFile);
    }
}
