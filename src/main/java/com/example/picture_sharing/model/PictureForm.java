package com.example.picture_sharing.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

// Menampung input form upload/edit. Validasi server ada di sini.
public class PictureForm {

    @NotBlank(message = "Judul wajib diisi")
    @Size(max = 100, message = "Judul maksimal 100 karakter")
    private String title;

    @NotBlank(message = "Deskripsi wajib diisi")
    @Size(max = 120, message = "Deskripsi maksimal 120 karakter")
    private String description;

    // Nama tag yang diketik pengguna sendiri (tanpa tanda #).
    // Tag yang belum ada di database akan dibuat otomatis saat disimpan.
    @NotEmpty(message = "Tambahkan minimal satu tag")
    @Size(max = 10, message = "Maksimal 10 tag")
    private List<String> tagNames = List.of();

    private MultipartFile file;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTagNames() {
        return tagNames;
    }

    public void setTagNames(List<String> tagNames) {
        this.tagNames = tagNames;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
