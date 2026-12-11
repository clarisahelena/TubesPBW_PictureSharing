package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.Tag;
import com.example.picture_sharing.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
public class HomeController {

    private final TagService tagService;

    public HomeController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/")
    public String home(Model model) {
        Map<String, String> tagIds = new HashMap<>();
        for (Tag tag : tagService.findAll()) {
            tagIds.put(tag.getName(), tag.getId());
        }

        model.addAttribute("tagIds", tagIds);
        return "home/home";
    }
}
