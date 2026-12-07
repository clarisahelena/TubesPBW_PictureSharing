package com.example.picture_sharing.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

// Menampung input form upload/edit. Validasi server ada di sini.
public class PictureForm {

    @NotBlank(message = "Deskripsi wajib diisi")
    @Size(max = 120, message = "Deskripsi maksimal 120 karakter")

    private String description;

    @NotEmpty(message = "Pilih minimal satu tag")
    private List<String> tagIds = List.of();

    private MultipartFile file;


    public void setDescription(String description) {
        this.description = description;
    }

    public void setTagIds(List<String> tagIds) {
        this.tagIds = tagIds;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTagIds() {
        return tagIds;
    }

    public MultipartFile getFile() {
        return file;
    }  

}