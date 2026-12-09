package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.RegisterForm;
import com.example.picture_sharing.service.UserService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    // dipanggil javascript waktu user lagi ngetik username
    // hasilnya json, contoh: {"available": true}
    @GetMapping("/register/check-username")
    @ResponseBody
    public Map<String, Boolean> checkUsername(@RequestParam String username) {
        boolean available = !userService.isUsernameTaken(username.trim());
        return Map.of("available", available);
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        // cek konfirmasi password. ga bisa pakai anotasi biasa, jadi dicek manual di sini
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(form.getUsername(), form.getFullName(), form.getPassword());
        } catch (IllegalArgumentException e) {
            // misal username ternyata sudah dipakai orang lain pas submit
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }

        // pesan ini ditampilkan di halaman login
        redirectAttributes.addFlashAttribute("successMessage", "Account created successfully. Please log in.");
        return "redirect:/login";
    }
}