package com.example.picture_sharing.service;

import java.io.File;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

// Menyimpan dan menghapus file gambar di folder uploads/.
// Sheryl juga memakai delete() saat menghapus user.
@Service
public class FileStorageService {

    private final File folder;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        // dijadikan alamat lengkap supaya tidak bergantung pada working directory
        this.folder = new File(uploadDir).getAbsoluteFile();
    }

    //Mengembalikan nama file yang tersimpan.
    //Melempar IllegalArgumentException (pesannya untuk user) kalau file tidak valid.
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File gambar wajib dipilih");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Ukuran file maksimal 5 MB");
        }

        // ekstensi ditentukan dari tipe file, bukan dari nama aslinya (lebih aman)
        String type = file.getContentType();
        String ext;
        if ("image/png".equals(type)) {
            ext = ".png";
        } else if ("image/jpeg".equals(type)) {
            ext = ".jpg";
        } else if ("image/gif".equals(type)) {
            ext = ".gif";
        } else {
            throw new IllegalArgumentException("File harus berupa gambar JPG, PNG, atau GIF");
        }

        // pastikan isinya benar-benar gambar (Content-Type dari browser bisa dipalsukan)
        try (InputStream in = file.getInputStream()) {
            if (ImageIO.read(in) == null) {
                throw new IllegalArgumentException("File bukan gambar yang valid");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("File gambar tidak dapat dibaca");
        }

        folder.mkdirs();   // buat folder uploads kalau belum ada

        // nama acak = waktu sekarang + angka acak; diulang kalau kebetulan sudah ada
        File target;
        String filename;
        do {
            filename = System.currentTimeMillis() + "-" + (int) (Math.random() * 1000000) + ext;
            target = new File(folder, filename);
        } while (target.exists());

        try {
            file.transferTo(target);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal menyimpan file", e);
        }
        return filename;
    }

    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        // tolak nama yang mencoba keluar dari folder uploads, mis. "../../x"
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return;
        }
        new File(folder, filename).delete();
    }
} 