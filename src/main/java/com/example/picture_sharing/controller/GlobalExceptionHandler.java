package com.example.picture_sharing.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    // File melebihi batas multipart: kembali ke form dengan pesan, bukan halaman error.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleTooLarge(HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", "Ukuran file terlalu besar (maksimal 5 MB)");

        String path = request.getServletPath();   

        //upload foto profil kebesaran maka kembali ke halaman profil
        if (path.startsWith("/profile")) {
            return "redirect:/profile";
        }

        if (path.endsWith("/edit")) {
            return "redirect:" + path;           
        }
        return "redirect:/pictures/new";
    }
}