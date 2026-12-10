package com.example.picture_sharing.model;

// satu batang di grafik: label bulan (mis. "Dec 2026") dan jumlah gambar yang diunggah di bulan itu
public record UploadStat(String label, long total) {
}
