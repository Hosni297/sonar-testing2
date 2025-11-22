package com.example.librarymanagementsystem.domain;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    @Test
    void checkPasswordShouldReturnTrueForCorrectPassword() {
        Admin admin = new Admin("admin", "secret");
        assertTrue(admin.checkPassword("secret"));
    }

    @Test
    void checkPasswordShouldReturnFalseForWrongPassword() {
        Admin admin = new Admin("admin", "secret");
        assertFalse(admin.checkPassword("not-secret"));
    }

    @Test
    void getUsernameShouldReturnUsername() {
        Admin admin = new Admin("admin", "secret");
        assertEquals("admin", admin.getUsername());
    }
}
