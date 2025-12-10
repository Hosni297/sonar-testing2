package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CDTest {

    @Test
    void constructorShouldSetFields() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        
        assertEquals("CD-001", cd.getId());
        assertEquals("Thriller", cd.getTitle());
        assertEquals("Michael Jackson", cd.getArtist());
        assertFalse(cd.isBorrowed());
    }

    @Test
    void constructorShouldThrowIfIdIsNull() {
        assertThrows(NullPointerException.class,
                () -> new CD(null, "Title", "Artist"));
    }

    @Test
    void constructorShouldThrowIfTitleIsNull() {
        assertThrows(NullPointerException.class,
                () -> new CD("CD-001", null, "Artist"));
    }

    @Test
    void constructorShouldThrowIfArtistIsNull() {
        assertThrows(NullPointerException.class,
                () -> new CD("CD-001", "Title", null));
    }

    @Test
    void borrowShouldSetBorrowedToTrue() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        assertFalse(cd.isBorrowed());
        
        cd.borrow();
        assertTrue(cd.isBorrowed());
    }

    @Test
    void borrowShouldThrowIfAlreadyBorrowed() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        cd.borrow();
        
        assertThrows(IllegalStateException.class,
                () -> cd.borrow(),
                "Should not allow borrowing already borrowed CD");
    }

    @Test
    void returnItemShouldSetBorrowedToFalse() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        cd.borrow();
        assertTrue(cd.isBorrowed());
        
        cd.returnItem();
        assertFalse(cd.isBorrowed());
    }

    @Test
    void returnItemCanBeCalledMultipleTimes() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        cd.returnItem();
        cd.returnItem(); // Should not throw
        assertFalse(cd.isBorrowed());
    }

    @Test
    void getDueDaysShouldReturn7() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        assertEquals(7, cd.getDueDays());
    }

    @Test
    void toStringShouldContainIdTitleAndArtist() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        String str = cd.toString();
        
        assertTrue(str.contains("CD-001"));
        assertTrue(str.contains("Thriller"));
        assertTrue(str.contains("Michael Jackson"));
    }

    @Test
    void getIdShouldReturnId() {
        CD cd = new CD("CD-123", "Album", "Artist");
        assertEquals("CD-123", cd.getId());
    }

    @Test
    void getTitleShouldReturnTitle() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        assertEquals("Thriller", cd.getTitle());
    }

    @Test
    void getArtistShouldReturnArtist() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        assertEquals("Michael Jackson", cd.getArtist());
    }
}

