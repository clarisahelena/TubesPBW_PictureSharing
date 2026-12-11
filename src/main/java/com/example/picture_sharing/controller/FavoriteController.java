package com.example.picture_sharing.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.picture_sharing.repository.UserRepository;
import com.example.picture_sharing.service.FavoriteService;

@RestController
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserRepository userRepository;

    public FavoriteController(FavoriteService favoriteService, UserRepository userRepository) {
        this.favoriteService = favoriteService;
        this.userRepository = userRepository;
    }

    @PostMapping("/pictures/{id}/favorite")
    public Map<String, Boolean> toggleFavorite(@PathVariable String id, Principal principal) {
        // sama seperti currentUserId() di PictureController
        String userId = userRepository.findByUsername(principal.getName())
                .map(user -> user.id().toString())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        boolean favorited = favoriteService.toggle(userId, id);
        return Map.of("favorited", favorited);
    }
}