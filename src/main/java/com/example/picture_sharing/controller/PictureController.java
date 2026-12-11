package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.repository.UserRepository;
import com.example.picture_sharing.service.FavoriteService;
import com.example.picture_sharing.service.PictureService;
import jakarta.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PictureController {

    private static final int PAGE_SIZE = 15;

    private final PictureService service;
    private final UserRepository userRepository;
    private final FavoriteService favoriteService;

    public PictureController(PictureService service, UserRepository userRepository,
            FavoriteService favoriteService) {
        this.service = service;
        this.userRepository = userRepository;
        this.favoriteService = favoriteService;
    }

    // ngambil id user yang lagi login dari username-nya.
    // kalau guest (belum login), principal-nya null, jadi balikin null aja.
    private String currentUserId(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByUsername(principal.getName())
                .map(user -> user.id().toString())
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    // ngecek apakah gambar ini punya user yang lagi login.
    // kalau userId null (guest), langsung false, jadi guest ga bisa edit atau hapus.
    private boolean isOwner(PictureView picture, String userId) {
        return picture != null && userId != null && picture.getUserId().equals(userId);
    }

    // nentuin field mana yang nampilin error.
    // kalau pesannya nyebut tag, errornya ditaruh di field tag. selain itu di field file
    private String errorFieldFor(IllegalArgumentException e) {
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        return message.contains("tag") ? "tagNames" : "file";
    }

    // gallery, my pictures, detail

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
            @RequestParam(defaultValue = "uploads") String tab,
            @RequestParam(defaultValue = "1") int page,
            Model model, Principal principal) {
        String userId = currentUserId(principal);
        GalleryQuery query = new GalleryQuery(q, tags, userId, page, PAGE_SIZE);
        // tab "favorites" = gambar yang difavoritkan, selain itu = gambar yang diupload sendiri
        query.setFavoritesOnly(tab.equals("favorites"));
        fillGalleryModel(model, query, userId);
        model.addAttribute("basePath", "/my-pictures");
        model.addAttribute("myPictures", true);
        model.addAttribute("tab", tab);
        // pakai template yang sama kayak gallery
        return "pictures/gallery";
    }

    // isi model yang sama buat /gallery dan /my-pictures.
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

        // id gambar yang difavoritkan user ini (guest = kosong), buat ikon hati
        model.addAttribute("favoriteIds",
                userId == null ? List.of() : favoriteService.getFavoriteIds(userId));

        // q & tags yang udah di-encode, dipakai buat link paginasi
        String filter = "";

        if (query.getQ() != null && !query.getQ().isBlank()) {
            filter += "&q=" + URLEncoder.encode(query.getQ().trim(), StandardCharsets.UTF_8);
        }

        for (String tagId : query.getTagIds()) {
            filter += "&tags=" + URLEncoder.encode(tagId, StandardCharsets.UTF_8);
        }

        // supaya pindah halaman tetap di tab favorit
        if (query.isFavoritesOnly()) {
            filter += "&tab=favorites";
        }

        model.addAttribute("filterQuery", filter);
    }

    @GetMapping("/pictures/{id}")
    public String detail(@PathVariable String id, Model model,
            RedirectAttributes redirect, Principal principal) {
        PictureView picture = service.getDetail(id);
        if (picture == null) {
            redirect.addFlashAttribute("errorMessage", "Picture not found");
            return "redirect:/gallery";
        }

        String userId = currentUserId(principal);

        model.addAttribute("picture", picture);
        // guest dapet null di sini, jadi template harus ngecek dulu sebelum nampilin
        // tombol edit/hapus/favorit
        model.addAttribute("currentUserId", userId);
        model.addAttribute("favorited", userId != null && favoriteService.isFavorite(userId, id));
        return "pictures/detail";
    }

    @GetMapping("/pictures/{id}/metadata")
    @ResponseBody
    public ResponseEntity<PictureMetadata> pictureMetadata(@PathVariable String id) {
        PictureView picture = service.getDetail(id);
        if (picture == null) {
            return ResponseEntity.notFound().build();
        }

        List<String> tags = picture.getTags().stream().map(Tag::getName).toList();
        return ResponseEntity.ok(new PictureMetadata(picture.getDescription(), tags));
    }

    public record PictureMetadata(String description, List<String> tags) {}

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
                redirect.addFlashAttribute("successMessage", "Picture uploaded successfully");
                return "redirect:/pictures/" + id;
            } catch (IllegalArgumentException e) {
                // file ga valid atau tag bermasalah, tampilin errornya di field yang sesuai
                result.rejectValue(errorFieldFor(e), "invalid", e.getMessage());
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
            redirect.addFlashAttribute("errorMessage", "Picture not found");
            return "redirect:/gallery";
        }

        // isi form pake data lama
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
            redirect.addFlashAttribute("errorMessage", "Picture not found");
            return "redirect:/gallery";
        }

        if (!result.hasErrors()) {
            try {
                if (service.edit(id, userId, form)) {
                    redirect.addFlashAttribute("successMessage", "Picture updated successfully");
                    return "redirect:/pictures/" + id;
                }
                redirect.addFlashAttribute("errorMessage", "Picture not found");
                return "redirect:/gallery";
            } catch (IllegalArgumentException e) {
                // sama kayak upload, error ditampilin di field yang sesuai
                result.rejectValue(errorFieldFor(e), "invalid", e.getMessage());
            }
        }

        model.addAttribute("picture", picture);
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", true);
        return "pictures/form";
    }

    // delete

    @PostMapping("/pictures/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect, Principal principal) {
        if (service.delete(id, currentUserId(principal))) {
            redirect.addFlashAttribute("successMessage", "Picture deleted successfully");
        } else {
            redirect.addFlashAttribute("errorMessage", "Picture not found");
        }
        return "redirect:/gallery";
    }
}
