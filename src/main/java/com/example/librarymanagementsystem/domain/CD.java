package com.example.librarymanagementsystem.domain;

import java.util.Objects;

public class CD implements LibraryItem {

    private final String title;
    private final String artist;
    private final String id;
    private boolean borrowed;

    public CD(String id, String title, String artist) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.artist = Objects.requireNonNull(artist);
        this.borrowed = false;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public void borrow() {
        if (borrowed) throw new IllegalStateException("CD already borrowed");
        borrowed = true;
    }

    @Override
    public void returnItem() {
        borrowed = false;
    }

    @Override
    public int getDueDays() {
        return 7; // الـ CDs تُستعار لمدة 7 أيام
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " - " + artist;
    }
}
