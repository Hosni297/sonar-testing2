package com.example.librarymanagementsystem.domain;

public interface LibraryItem {
    String getTitle();
    String getId();
    boolean isBorrowed();
    void borrow();
    void returnItem();
    int getDueDays();
}
