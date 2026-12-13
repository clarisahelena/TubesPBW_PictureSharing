package com.example.picture_sharing.model;

//akan diubah menjadi JSON saat dikirim ke browser.

// Contoh JSON : {"id":"1","name":"Nature","total":3,"cover":"/uploads/sample1.png"}
//
// id    : id koleksi
// name  : nama koleksi
// total : jumlah foto di dalam koleksi
// cover : URL foto terakhir yang ditambahkan; null klo koleksi masih kosong
public record CollectionSummary(String id, String name, long total, String cover) {

}