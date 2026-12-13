package com.example.picture_sharing.model;

// Data satu foto di dalam sebuah koleksi

// Contoh JSON: {"id":"5","title":"Ini foto","image":"/uploads/sample1.png"}
public record CollectionPicture(String id, String title, String image) {

}