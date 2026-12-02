package com.example.picture_sharing.model;

import java.util.ArrayList;
import java.util.List;

// Membungkus parameter pencarian gallery.
public class GalleryQuery {
    private String q;                              
    private List<String> tagIds; 
    private int page;                        
    private int size;

    public GalleryQuery(String q, List<String> tagIds, int page, int size) {
        this.q = q;

        if (tagIds == null) {
            this.tagIds = new ArrayList<>();
        } else {
            this.tagIds = tagIds;
        }
        
        this.page = page;
        this.size = size;
    }
    public String getQ() {
        return q;
    }
    public List<String> getTagIds() {
        return tagIds;
    }
    public int getPage() {
        return page;
    }
    public int getSize() {
        return size;
    }


   
}