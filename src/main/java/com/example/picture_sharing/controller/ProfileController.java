package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.service.PictureService;
import com.example.picture_sharing.service.ProfileService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Halaman profil user yang sedang login. Semua URL /profile/** sudah otomatis wajib login
// karena SecurityConfig punya aturan .anyRequest().authenticated()
@Controller
public class ProfileController {

    // jumlah gambar yang dipratinjau di profil. selengkapnya ada di /my-pictures
    private static final int PREVIEW_SIZE = 6;

    private final ProfileService profileService;
    private final PictureService pictureService;

    public ProfileController(ProfileService profileService, PictureService pictureService) {
        this.profileService = profileService;
        this.pictureService = pictureService;
    }

    // isi model yang dibutuhkan template profil (dipakai GET dan POST yang gagal validasi)
    private void fillModel(Model model, ProfileView profile) {
        List<UploadStat> stats = profileService.getUploadStats(profile.id());

        // dikirim ke JavaScript lewat atribut data-* di <canvas>/<svg>, dipisah koma
        StringBuilder labels = new StringBuilder();
        StringBuilder values = new StringBuilder();
        for (UploadStat s : stats) {
            if (labels.length() > 0) {
                labels.append(",");
                values.append(",");
            }
            labels.append(s.label());
            values.append(s.total());
        }

        GalleryQuery query = new GalleryQuery(null, null, String.valueOf(profile.id()), 1, PREVIEW_SIZE);

        model.addAttribute("profile", profile);
        model.addAttribute("chartLabels", labels.toString());
        model.addAttribute("chartValues", values.toString());
        model.addAttribute("pictures", pictureService.getGallery(query).getItems());
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        ProfileView profile = profileService.getProfile(principal.getName());
        model.addAttribute("nameForm", new ProfileNameForm(profile.fullName()));
        model.addAttribute("passwordForm", new ChangePasswordForm());
        fillModel(model, profile);
        return "profile/profile";
    }

    // edit nama lengkap

    @PostMapping("/profile/name")
    public String updateName(@Valid @ModelAttribute("nameForm") ProfileNameForm form,
            BindingResult result, Model model,
            RedirectAttributes redirect, Principal principal) {
        if (!result.hasErrors()) {
            profileService.updateFullName(principal.getName(), form.getFullName());
            redirect.addFlashAttribute("successMessage", "Full name updated.");
            return "redirect:/profile";
        }
        model.addAttribute("passwordForm", new ChangePasswordForm());
        fillModel(model, profileService.getProfile(principal.getName()));
        return "profile/profile";
    }

    // ganti password

    @PostMapping("/profile/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") ChangePasswordForm form,
            BindingResult result, Model model,
            RedirectAttributes redirect, Principal principal) {

        // konfirmasi password ga bisa pakai anotasi, jadi dicek manual (sama kayak register)
        if (form.getNewPassword() != null && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (!result.hasErrors()) {
            try {
                profileService.changePassword(principal.getName(),
                        form.getCurrentPassword(), form.getNewPassword());
                redirect.addFlashAttribute("successMessage", "Password changed successfully.");
                return "redirect:/profile";
            } catch (IllegalArgumentException e) {
                // password lama salah -> error di field password lama, selain itu di field password baru
                String field = e.getMessage().startsWith("Current") ? "currentPassword" : "newPassword";
                result.rejectValue(field, "invalid", e.getMessage());
            }
        }

        ProfileView profile = profileService.getProfile(principal.getName());
        model.addAttribute("nameForm", new ProfileNameForm(profile.fullName()));
        fillModel(model, profile);
        return "profile/profile";
    }

    // foto profil

    @PostMapping("/profile/avatar")
    public String updateAvatar(@RequestParam("avatar") MultipartFile file,
            RedirectAttributes redirect, Principal principal) {
        try {
            profileService.updateAvatar(principal.getName(), file);
            redirect.addFlashAttribute("successMessage", "Profile photo updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/avatar/delete")
    public String removeAvatar(RedirectAttributes redirect, Principal principal) {
        profileService.removeAvatar(principal.getName());
        redirect.addFlashAttribute("successMessage", "Profile photo removed.");
        return "redirect:/profile";
    }
}
