package com.example.picture_sharing.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// form "Ganti password" di halaman profil
public class ChangePasswordForm {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    // aturan sama dengan RegisterForm: 8-20 karakter
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 20, message = "Password must be 8 to 20 characters")
    private String newPassword;

    @NotBlank(message = "Please confirm your new password")
    private String confirmPassword;

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
