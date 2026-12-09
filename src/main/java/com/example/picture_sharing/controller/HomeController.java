package com.example.picture_sharing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // sementara "/" langsung dialihin ke gallery, biar pas buka localhost:8080 ga nyasar ke login.
    // nanti kalau homepage (slideshow, about us) dari ejan udah jadi, ganti lagi jadi: return "home";
    @GetMapping("/")
    public String home() {
        return "redirect:/gallery";
    }
}