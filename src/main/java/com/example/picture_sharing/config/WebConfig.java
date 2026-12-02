package com.example.picture_sharing.config;

import java.io.File;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

// Memetakan URL /uploads/** ke folder uploads/ di disk,
// karena gambar yang diunggah saat server jalan tidak ada di resources.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // alamat lengkap folder; "\" Windows diganti "/" supaya diterima sebagai alamat file:
        String path = new File(uploadDir).getAbsolutePath().replace("\\", "/");
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + path + "/");
    }
}