package com.example.picture_sharing.service;

import com.example.picture_sharing.model.AppUser;
import com.example.picture_sharing.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Username tidak ditemukan"));

        // kalau roles() otomatis nambahin awalan ROLE_, jadi "ADMIN" dan jadi "ROLE_ADMIN"
        return org.springframework.security.core.userdetails.User
            .withUsername(user.username())
            .password(user.passwordHash())
            .roles(user.role())
            .build();
    }
}