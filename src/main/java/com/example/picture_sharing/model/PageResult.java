package com.example.picture_sharing.model;

import java.util.List;

//Pengganti Page milik Spring Data: isi satu halaman + info halaman.
public class PageResult<T> {
    private List<T> items;
    private int page;
    private int size;
    private long totalItems;

    public PageResult(List<T> items, int page, int size, long totalItems) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
    }
    public List<T> getItems() {
        return items;
    }
    public int getPage() {
        return page;
    }
    public int getSize() {
        return size;
    }
    public long getTotalItems() {
        return totalItems;
    }
    public int getTotalPages() {
        int pages = (int) ((totalItems + size - 1) / size);
        if (pages < 1) {
            pages = 1;  
        }
        return pages;
    }
    public boolean isHasPrevious() { 
        return page > 1; 
    }
    public boolean isHasNext() { 
        return page < getTotalPages(); 
    }
}