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
    void checkPasswordShouldReturnFalseForEmptyPassword() {
        Admin admin = new Admin("admin", "secret");
        assertFalse(admin.checkPassword(""));
    }

    @Test
    void checkPasswordShouldReturnFalseForNullPassword() {
        Admin admin = new Admin("admin", "secret");
        assertFalse(admin.checkPassword(null));
    }

    @Test
    void getUsernameShouldReturnUsername() {
        Admin admin = new Admin("admin", "secret");
        assertEquals("admin", admin.getUsername());
    }

    @Test
    void constructorShouldThrowIfUsernameIsNull() {
        assertThrows(NullPointerException.class,
                () -> new Admin(null, "password"));
    }

    @Test
    void constructorShouldThrowIfPasswordIsNull() {
        assertThrows(NullPointerException.class,
                () -> new Admin("admin", null));
    }

    @Test
    void constructorShouldAcceptEmptyStrings() {
        Admin admin = new Admin("", "");
        assertEquals("", admin.getUsername());
        assertTrue(admin.checkPassword(""));
    }

    @Test
    void checkPasswordShouldBeCaseSensitive() {
        Admin admin = new Admin("admin", "Secret");
        assertTrue(admin.checkPassword("Secret"));
        assertFalse(admin.checkPassword("secret"));
    }
}
