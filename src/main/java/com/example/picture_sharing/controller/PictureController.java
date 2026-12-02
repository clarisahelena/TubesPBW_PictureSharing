package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.service.PictureService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PictureController {

    private final PictureService service;

    public PictureController(PictureService service) {
        this.service = service;
    }

    // SEMENTARA (NANTI MAU DISESUAIN LAGI SAMA BUATAN SHERYL)
    private String currentUserId() {
        return "2";
    }

    private boolean isOwner(PictureView picture) {
        return picture != null && picture.getUserId().equals(currentUserId());
    }

    //gallery & detail
    @GetMapping("/gallery")
    public String gallery(@RequestParam(required = false) String q, @RequestParam(name = "tags", required = false) List<String> tags, @RequestParam(defaultValue = "1") int page, Model model) {
        
        GalleryQuery query = new GalleryQuery(q, tags, page, 6);
        PageResult<PictureView> result = service.getGallery(query);

        model.addAttribute("pictures", result.getItems());
        model.addAttribute("currentPage", result.getPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("size", result.getSize());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("keyword", q);
        model.addAttribute("selectedTags", query.getTagIds());
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("currentUserId", currentUserId());

        return "pictures/gallery";
    }

    @GetMapping("/pictures/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes redirect) {
        PictureView picture = service.getDetail(id);
        if (picture == null) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        model.addAttribute("picture", picture);
        model.addAttribute("currentUserId", currentUserId());

        return "pictures/detail";
    }

    //upload
    @GetMapping("/pictures/new")
    public String newForm(Model model) {
        model.addAttribute("form", new PictureForm());
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", false);
        return "pictures/form";
    }

    @PostMapping("/pictures")
    public String upload(@Valid @ModelAttribute("form") PictureForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                String id = service.upload(currentUserId(), form);
                redirect.addFlashAttribute("successMessage", "Gambar berhasil diunggah");
                return "redirect:/pictures/" + id;
            } catch (IllegalArgumentException e) {
                // file tidak valid: tampilkan pesannya di dekat field file
                result.rejectValue("file", "invalid", e.getMessage());
            }
        }

        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", false);
        return "pictures/form";
    }

    //edit
    @GetMapping("/pictures/{id}/edit")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes redirect) {
        PictureView picture = service.getDetail(id);
        if (!isOwner(picture)) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        // isi form dengan data lama
        PictureForm form = new PictureForm();
        form.setDescription(picture.getDescription());
        List<String> tagIds = new ArrayList<>();
        
        for (Tag tag : picture.getTags()) {
            tagIds.add(tag.getId());
        }
        form.setTagIds(tagIds);

        model.addAttribute("form", form);
        model.addAttribute("picture", picture);
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", true);
        return "pictures/form";
    }

    @PostMapping("/pictures/{id}/edit")
    public String edit(@PathVariable String id, @Valid @ModelAttribute("form") PictureForm form, BindingResult result, Model model, RedirectAttributes redirect) {
        PictureView picture = service.getDetail(id);
        if (!isOwner(picture)) {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
            return "redirect:/gallery";
        }

        if (!result.hasErrors()) {
            try {
                if (service.edit(id, currentUserId(), form)) {
                    redirect.addFlashAttribute("successMessage", "Gambar berhasil diperbarui");
                    return "redirect:/pictures/" + id;
                }
                redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
                return "redirect:/gallery";
            } catch (IllegalArgumentException e) {
                result.rejectValue("file", "invalid", e.getMessage());
            }
        }
        model.addAttribute("picture", picture);
        model.addAttribute("allTags", service.getAllTags());
        model.addAttribute("editing", true);

        return "pictures/form";
    }

    //hapus
    @PostMapping("/pictures/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect) {
        if (service.delete(id, currentUserId())) {
            redirect.addFlashAttribute("successMessage", "Gambar berhasil dihapus");
        } else {
            redirect.addFlashAttribute("errorMessage", "Gambar tidak ditemukan");
        }
        return "redirect:/gallery";
    }
}