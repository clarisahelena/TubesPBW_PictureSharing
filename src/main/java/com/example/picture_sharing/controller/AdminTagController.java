package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.PageResult;
import com.example.picture_sharing.model.Tag;
import com.example.picture_sharing.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tags")
public class AdminTagController {

    private final TagService tagService;

    public AdminTagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        PageResult<Tag> result = tagService.search(search, order, page);

        model.addAttribute("tags", result.getItems());
        model.addAttribute("currentPage", result.getPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("keyword", search);
        model.addAttribute("order", "desc".equalsIgnoreCase(order) ? "desc" : "asc");
        return "admin/tags";
    }

    // Post-Redirect-Get: ini tuh setelah simpan, halamannya dialihkan. kalau ntar user ngerefresh, formnya ga bakal kekirim dua kali
    @PostMapping
    public String create(@RequestParam String name, RedirectAttributes redirect) {
        try {
            tagService.create(name);
            redirect.addFlashAttribute("successMessage", "Tag added.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tags";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect) {
        try {
            tagService.delete(id);
            redirect.addFlashAttribute("successMessage", "Tag deleted. Pictures with this tag were kept.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tags";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("stats", tagService.getStats());
        return "admin/tag-stats";
    }
}