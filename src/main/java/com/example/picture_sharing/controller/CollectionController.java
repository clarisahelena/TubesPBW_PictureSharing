
package com.example.picture_sharing.controller;

import com.example.picture_sharing.model.*;
import com.example.picture_sharing.repository.UserRepository;
import com.example.picture_sharing.service.CollectionService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Controller untuk menangani permintaan koleksi dari browser.
@RestController
@RequestMapping("/collections")
public class CollectionController {

    private final CollectionService service;
    private final UserRepository userRepository;

    public CollectionController(CollectionService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    //Data nama koleksi dari request JSON.
    public record NameRequest(String name) {

    }

    //ambil ID user yang sedang login.
    private String currentUserId(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> user.id().toString()) .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    //Mengembalikan pesan error dengan status 400.
    private ResponseEntity<Map<String, String>> error(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    // ambil daftar koleksi user.
    @GetMapping
    public List<CollectionSummary> list(Principal principal) {
        return service.list(currentUserId(principal));
    }

    //membuat koleksi baru.
    @PostMapping
    public ResponseEntity<?> create(@RequestBody NameRequest body, Principal principal) {
        try {
            String id = service.create(currentUserId(principal), body.name());
            return ResponseEntity.status(201).body(Map.of("id", id));

        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
    }

    //menghapus koleksi.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, Principal principal) {
        if (service.delete(currentUserId(principal), id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // mengambil foto dalam koleksi.
    @GetMapping("/{id}/pictures")
    public ResponseEntity<List<CollectionPicture>> pictures(@PathVariable String id, Principal principal) {
        List<CollectionPicture> pictures = service.getPictures(currentUserId(principal), id);
        if (pictures == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pictures);
    }

    // Menambahkan foto ke koleksi.
    @PostMapping("/{id}/pictures/{pictureId}")
    public ResponseEntity<?> addPicture(@PathVariable String id, @PathVariable String pictureId,
            Principal principal) {
        try {
            service.addPicture(currentUserId(principal), id, pictureId);
            return ResponseEntity.status(201).build();
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
    }

    // Menghapus foto dari koleksi.
    @DeleteMapping("/{id}/pictures/{pictureId}")
    public ResponseEntity<Void> removePicture(@PathVariable String id, @PathVariable String pictureId, Principal principal) {
        if (service.removePicture(currentUserId(principal), id, pictureId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Mengecek koleksi tempat foto disimpan.
    @GetMapping("/of-picture/{pictureId}")
    public Map<String, String> ofPicture(@PathVariable String pictureId, Principal principal) {
        String name = service.findCollectionNameOfPicture(currentUserId(principal), pictureId);
        if (name == null) {
            return Map.of();
        } else {
            Map<String, String> result = new java.util.HashMap<>();
            result.put("name", name);
            return result;
        }
    }
}
