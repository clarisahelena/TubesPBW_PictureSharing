package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.repository.UserRepository;
import com.example.picture_sharing.service.PictureService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class PictureController {

    private static final int PAGE_SIZE = 6;

    private final PictureService service;
    private final UserRepository userRepository;

    public PictureController(PictureService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    // Mengambil id user yang sedang login dari username-nya.
    private String currentUserId(Principal principal) {
        return userRepository.findByUsername(principal.getName())
            .map(user -> user.id().toString())
            .orElseThrow(() -> new IllegalStateException("User tidak ditemukan"));
    }

    private boolean isOwner(PictureView picture, String userId) {
        return picture != null && picture.getUserId().equals(userId);
    }

    // gallery, my-pictures & detail

    @GetMapping("/gallery")
    public String gallery(@RequestParam(required = false) String q,
                          @RequestParam(name = "tags", required = false) List<String> tags,
                          @RequestParam(defaultValue = "1") int page,
                          Model model, Principal principal) {
        String userId = currentUserId(principal);
        GalleryQuery query = new GalleryQuery(q, tags, page, PAGE_SIZE);
        fillGalleryModel(model, query, userId);
        model.addAttribute("basePath", "/gallery");
        model.addAttribute("myPictures", false);
        return "pictures/gallery";
    }

    @GetMapping("/my-pictures")
    public String myPictures(@RequestParam(required = false) String q,
                             @RequestParam(name = "tags", required = false) List<String> tags,
                             @RequestParam(defaultValue = "1") int page,
                             Model model, Principal principal) {
        String userId = currentUserId(principal);
        GalleryQuery query = new GalleryQuery(q, tags, userId, page, PAGE_SIZE);
        fillGalleryModel(model, query, userId);
        model.addAttribute("basePath", "/my-pictures");
        model.addAttribute("myPictures", true);
        return "pictures/gallery";   // memakai template yang sama dengan gallery
    }

    // Isi model yang sama untuk /gallery dan /my-pictures.
    private void fillGalleryModel(Model model, GalleryQuery query, String userId) {
        PageResult<PictureView> result = service.getGallery(query);

        model.addAttribute("pictures", result.getItems());
        model.addAttribute("currentPage", result.getPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("size", result.getSize());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("keyword", query.getQ());
        model.addAttribute("selectedTags", query.getTagIds());
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("currentUserId", userId);

        // q & tags yang sudah di-encode, dipakai link paginasi
        String filter = "";

        if (query.getQ() != null && !query.getQ().isBlank()) {
            filter += "&q=" + URLEncoder.encode(query.getQ().trim(), StandardCharsets.UTF_8);
        }

        for (String tagId : query.getTagIds()) {
            filter += "&tags=" + URLEncoder.encode(tagId, StandardCharsets.UTF_8);
        }

        model.addAttribute("filterQuery", filter);    
    }

    @GetMapping("/pictures/{id}")
    public String detail(@PathVariable String id, Model model,
                         RedirectAttributes redirect, Principal principal) {
        PictureView picture = service.getDetail(id);
        if (picture == null) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        model.addAttribute("picture", picture);
        model.addAttribute("currentUserId", currentUserId(principal));
        return "pictures/detail";
    }

    // upload

    @GetMapping("/pictures/new")
    public String newForm(Model model) {
        model.addAttribute("form", new PictureForm());
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", false);
        return "pictures/form";
    }

    @PostMapping("/pictures")
    public String upload(@Valid @ModelAttribute("form") PictureForm form, BindingResult result,
                         Model model, RedirectAttributes redirect, Principal principal) {
        if (!result.hasErrors()) {
            try {
                String id = service.upload(currentUserId(principal), form);
                redirect.addFlashAttribute("successMessage", "Gambar berhasil diunggah");
                return "redirect:/pictures/" + id;
            } catch (IllegalArgumentException e) {
                // file tidak valid: tampilkan pesannya di dekat field file
                // pesan tag ke field tag, selain itu (file tidak valid) ke field file
                String field = e.getMessage() != null && e.getMessage().contains("tag") ? "tagNames" : "file";
                result.rejectValue(field, "invalid", e.getMessage());
            }
        }

        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", false);
        return "pictures/form";
    }

    // edit

    @GetMapping("/pictures/{id}/edit")
    public String editForm(@PathVariable String id, Model model,
                           RedirectAttributes redirect, Principal principal) {
        PictureView picture = service.getDetail(id);
        if (!isOwner(picture, currentUserId(principal))) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        // isi form dengan data lama
        PictureForm form = new PictureForm();
        form.setTitle(picture.getTitle());
        form.setDescription(picture.getDescription());
        List<String> tagNames = new ArrayList<>();
        for (Tag tag : picture.getTags()) {
            tagNames.add(tag.getName());
        }
        form.setTagNames(tagNames);

        model.addAttribute("form", form);
        model.addAttribute("picture", picture);
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", true);
        return "pictures/form";
    }

    @PostMapping("/pictures/{id}/edit")
    public String edit(@PathVariable String id, @Valid @ModelAttribute("form") PictureForm form,
                       BindingResult result, Model model,
                       RedirectAttributes redirect, Principal principal) {
        String userId = currentUserId(principal);
        PictureView picture = service.getDetail(id);
        if (!isOwner(picture, userId)) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        if (!result.hasErrors()) {
            try {
                if (service.edit(id, userId, form)) {
                    redirect.addFlashAttribute("successMessage", "Gambar berhasil diperbarui");
                    return "redirect:/pictures/" + id;
                }
                redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
                return "redirect:/gallery";
            } catch (IllegalArgumentException e) {
                // pesan tag ke field tag, selain itu (file tidak valid) ke field file
                String field = e.getMessage() != null && e.getMessage().contains("tag") ? "tagNames" : "file";
                result.rejectValue(field, "invalid", e.getMessage());
            }
        }

        model.addAttribute("picture", picture);
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", true);
        return "pictures/form";
    }

    // hapus

    @PostMapping("/pictures/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect, Principal principal) {
        if (service.delete(id, currentUserId(principal))) {
            redirect.addFlashAttribute("successMessage", "Gambar berhasil dihapus");
        } else {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
        }
        return "redirect:/gallery";
    }
}