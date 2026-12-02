package com.example.picture_sharing.service;

import com.example.picture_sharing.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String fullName, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken, please choose another one.");
        }
        // Password asli tidak disimpan, hanya hash-nya
        String hash = passwordEncoder.encode(rawPassword);
        userRepository.save(username, fullName, hash);
    }
}