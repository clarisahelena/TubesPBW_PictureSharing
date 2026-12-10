package com.example.picture_sharing.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// form "Edit nama lengkap" di halaman profil
public class ProfileNameForm {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    public ProfileNameForm() {
    }

    public ProfileNameForm(String fullName) {
        this.fullName = fullName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
