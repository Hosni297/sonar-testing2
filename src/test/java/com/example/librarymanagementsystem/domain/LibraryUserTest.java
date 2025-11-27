package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryUserTest {

    @Test
    void constructorShouldSetNameAndZeroFineBalance() {
        LibraryUser user = new LibraryUser("Alice");

        assertEquals("Alice", user.getName());
        assertEquals(0.0, user.getFineBalance());
        assertTrue(user.canBorrow(), "User with zero fine should be able to borrow");
    }

    @Test
    void canBorrowShouldBeFalseWhenFineBalanceIsPositive() {
        LibraryUser user = new LibraryUser("Alice");
        user.setFineBalance(10.0);

        assertFalse(user.canBorrow());
    }

    @Test
    void setFineBalanceShouldClampNegativeToZero() {
        LibraryUser user = new LibraryUser("Alice");
        user.setFineBalance(-5.0);

        assertEquals(0.0, user.getFineBalance());
    }

    @Test
    void addFineShouldIncreaseBalance() {
        LibraryUser user = new LibraryUser("Alice");
        user.addFine(5.0);
        user.addFine(3.0);

        assertEquals(8.0, user.getFineBalance());
        assertFalse(user.canBorrow());
    }

    @Test
    void addFineShouldRejectNegativeAmount() {
        LibraryUser user = new LibraryUser("Alice");
        assertThrows(IllegalArgumentException.class, () -> user.addFine(-1.0));
    }

    @Test
    void payFineShouldDecreaseBalanceAndNotGoBelowZero() {
        LibraryUser user = new LibraryUser("Alice");
        user.setFineBalance(10.0);

        user.payFine(4.0);
        assertEquals(6.0, user.getFineBalance());

        user.payFine(10.0); // overpay
        assertEquals(0.0, user.getFineBalance());
        assertTrue(user.canBorrow());
    }

    @Test
    void payFineShouldRejectNonPositiveAmount() {
        LibraryUser user = new LibraryUser("Alice");
        assertThrows(IllegalArgumentException.class, () -> user.payFine(0.0));
        assertThrows(IllegalArgumentException.class, () -> user.payFine(-1.0));
    }
}
