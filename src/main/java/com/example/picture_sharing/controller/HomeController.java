package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.GalleryQuery;
import com.example.picture_sharing.model.PictureView;
import com.example.picture_sharing.model.Tag;
import com.example.picture_sharing.model.TagStat;
import com.example.picture_sharing.service.PictureService;
import com.example.picture_sharing.service.TagService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// homepage (punya Ejan): banner, kategori populer, about us, statistik
@Controller
public class HomeController {

    private static final int MAX_CATEGORIES = 12;

    // satu kartu di bagian "Customize Your Categories"
    public record CategoryCard(String id, String name, long total, String imagePath) {}

    private final PictureService pictureService;
    private final TagService tagService;

    public HomeController(PictureService pictureService, TagService tagService) {
        this.pictureService = pictureService;
        this.tagService = tagService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // TagStat cuma punya nama + total, filter gallery butuh id tag
        Map<String, String> idByName = new HashMap<>();
        for (Tag tag : tagService.findAll()) {
            idByName.put(tag.getName(), tag.getId());
        }

        List<TagStat> stats = tagService.getStats(); // urut dari yang paling banyak dipakai
        List<CategoryCard> categories = new ArrayList<>();
        for (TagStat stat : stats) {
            if (categories.size() == MAX_CATEGORIES) {
                break;
            }
            String id = idByName.get(stat.name());
            if (stat.total() == 0 || id == null) {
                continue;
            }
            // sampul kartu = gambar terbaru yang punya tag ini
            List<PictureView> cover = pictureService
                    .getGallery(new GalleryQuery(null, List.of(id), 1, 1))
                    .getItems();
            String imagePath = cover.isEmpty() ? null : cover.get(0).getImagePath();
            categories.add(new CategoryCard(id, stat.name(), stat.total(), imagePath));
        }

        long totalPictures = pictureService.getGallery(new GalleryQuery(null, null, 1, 1)).getTotalItems();

        model.addAttribute("categories", categories);
        model.addAttribute("totalPictures", totalPictures);
        model.addAttribute("totalTags", stats.size());
        return "home/home";
    }
}
