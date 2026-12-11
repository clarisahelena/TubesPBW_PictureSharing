package com.example.picture_sharing.controller;

import com.example.picture_sharing.service.AdminPictureService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// semua url di /admin/** otomatis cuma bisa diakses role ADMIN (lihat SecurityConfig)
@Controller
@RequestMapping("/admin/pictures")
public class AdminPictureController {

    private final AdminPictureService service;

    public AdminPictureController(AdminPictureService service) {
        this.service = service;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        if (service.deletePicture(id)) {
            redirect.addFlashAttribute("successMessage", "Picture removed by admin");
        } else {
            redirect.addFlashAttribute("errorMessage", "Picture not found");
        }
        return "redirect:/gallery";
    }
}