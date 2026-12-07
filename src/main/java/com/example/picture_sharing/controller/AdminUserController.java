package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.PageResult;
import com.example.picture_sharing.model.UserSummary;
import com.example.picture_sharing.service.UserService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String search,
            @RequestParam(defaultValue = "username") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        PageResult<UserSummary> result = userService.search(search, sort, order, page);

        model.addAttribute("users", result.getItems());
        model.addAttribute("currentPage", result.getPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalItems", result.getTotalItems());
        model.addAttribute("hasPrevious", result.isHasPrevious());
        model.addAttribute("hasNext", result.isHasNext());
        model.addAttribute("keyword", search);
        // nilai yang dikirim ke template dinormalisasi, supaya dropdown di halaman selalu cocok
        model.addAttribute("sort", "name".equalsIgnoreCase(sort) ? "name" : "username");
        model.addAttribute("order", "desc".equalsIgnoreCase(order) ? "desc" : "asc");
        return "admin/users";
    }

    // principal isinya user yang sedang login (username)
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, Principal principal, RedirectAttributes redirect) {
        try {
            userService.deleteUser(id, principal.getName());
            redirect.addFlashAttribute("successMessage", "User deleted, along with their pictures.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}