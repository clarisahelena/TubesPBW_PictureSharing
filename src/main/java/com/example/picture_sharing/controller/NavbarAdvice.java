package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.ProfileView;
import com.example.picture_sharing.service.ProfileService;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// menampilkan (foto + nama) untuk navbar di semua halaman,
@ControllerAdvice
public class NavbarAdvice {

    private final ProfileService profileService;

    public NavbarAdvice(ProfileService profileService) {
        this.profileService = profileService;
    }

    // "navUser" bisa dipakai di template mana pun. null kalau belum login.
    @ModelAttribute("navUser")
    public ProfileView navUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        try {
            return profileService.getProfile(principal.getName());
        } catch (IllegalStateException e) {
            return null; // user tidak ditemukan di database
        }
    }
}