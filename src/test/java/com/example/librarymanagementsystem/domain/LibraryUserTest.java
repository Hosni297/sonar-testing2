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

    @Test
    void constructorWithEmailShouldSetNameAndEmail() {
        LibraryUser user = new LibraryUser("Alice", "alice@example.com");
        assertEquals("Alice", user.getName());
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void constructorWithEmailShouldThrowIfNameIsNull() {
        assertThrows(NullPointerException.class,
                () -> new LibraryUser(null, "alice@example.com"));
    }

    @Test
    void constructorWithEmailShouldThrowIfEmailIsNull() {
        assertThrows(NullPointerException.class,
                () -> new LibraryUser("Alice", null));
    }

    @Test
    void constructorWithoutEmailShouldGenerateEmail() {
        LibraryUser user = new LibraryUser("Alice");
        assertEquals("Alice", user.getName());
        assertTrue(user.getEmail().contains("alice"));
        assertTrue(user.getEmail().contains("@example.com"));
    }

    @Test
    void constructorWithoutEmailShouldHandleSpacesInName() {
        LibraryUser user = new LibraryUser("Alice Smith");
        assertEquals("Alice Smith", user.getName());
        assertTrue(user.getEmail().contains("alice.smith"));
    }

    @Test
    void getEmailShouldReturnEmail() {
        LibraryUser user = new LibraryUser("Alice", "alice@example.com");
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void addLoanShouldAddLoanToList() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        Loan loan = new Loan(book, user, java.time.LocalDate.now());
        
        user.addLoan(loan);
        assertEquals(1, user.getLoans().size());
        assertTrue(user.getLoans().contains(loan));
    }

    @Test
    void removeLoanShouldRemoveLoanFromList() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        Loan loan = new Loan(book, user, java.time.LocalDate.now());
        
        user.addLoan(loan);
        user.removeLoan(loan);
        assertEquals(0, user.getLoans().size());
    }

    @Test
    void hasActiveLoansShouldReturnFalseWhenNoLoans() {
        LibraryUser user = new LibraryUser("Alice");
        assertFalse(user.hasActiveLoans());
    }

    @Test
    void hasActiveLoansShouldReturnTrueWhenHasUnreturnedLoan() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        Loan loan = new Loan(book, user, java.time.LocalDate.now());
        
        user.addLoan(loan);
        assertTrue(user.hasActiveLoans());
    }

    @Test
    void hasActiveLoansShouldReturnFalseWhenAllLoansReturned() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        Loan loan = new Loan(book, user, java.time.LocalDate.now());
        
        user.addLoan(loan);
        loan.markReturned(java.time.LocalDate.now());
        assertFalse(user.hasActiveLoans());
    }

    @Test
    void hasOverdueBooksShouldReturnFalseWhenNoLoans() {
        LibraryUser user = new LibraryUser("Alice");
        assertFalse(user.hasOverdueBooks(java.time.LocalDate.now()));
    }

    @Test
    void hasOverdueBooksShouldReturnTrueWhenHasOverdueLoan() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        java.time.LocalDate borrowDate = java.time.LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        user.addLoan(loan);
        java.time.LocalDate overdueDate = borrowDate.plusDays(29);
        assertTrue(user.hasOverdueBooks(overdueDate));
    }

    @Test
    void hasOverdueBooksShouldReturnFalseWhenLoanNotOverdue() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        java.time.LocalDate borrowDate = java.time.LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        user.addLoan(loan);
        java.time.LocalDate notOverdueDate = borrowDate.plusDays(20);
        assertFalse(user.hasOverdueBooks(notOverdueDate));
    }

    @Test
    void hasOverdueBooksShouldReturnFalseWhenLoanReturned() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        java.time.LocalDate borrowDate = java.time.LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        user.addLoan(loan);
        loan.markReturned(borrowDate.plusDays(10));
        java.time.LocalDate overdueDate = borrowDate.plusDays(29);
        assertFalse(user.hasOverdueBooks(overdueDate));
    }

    @Test
    void canBorrowWithDateShouldReturnTrueWhenNoFinesAndNoOverdue() {
        LibraryUser user = new LibraryUser("Alice");
        assertTrue(user.canBorrow(java.time.LocalDate.now()));
    }

    @Test
    void canBorrowWithDateShouldReturnFalseWhenHasFines() {
        LibraryUser user = new LibraryUser("Alice");
        user.setFineBalance(10.0);
        assertFalse(user.canBorrow(java.time.LocalDate.now()));
    }

    @Test
    void canBorrowWithDateShouldReturnFalseWhenHasOverdueBooks() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        java.time.LocalDate borrowDate = java.time.LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        user.addLoan(loan);
        java.time.LocalDate overdueDate = borrowDate.plusDays(29);
        assertFalse(user.canBorrow(overdueDate));
    }

    @Test
    void getLoansShouldReturnListOfLoans() {
        LibraryUser user = new LibraryUser("Alice");
        Book book = new Book("Title", "Author", "ISBN");
        Loan loan = new Loan(book, user, java.time.LocalDate.now());
        
        user.addLoan(loan);
        assertEquals(1, user.getLoans().size());
    }

    @Test
    void toStringShouldContainNameEmailAndFineBalance() {
        LibraryUser user = new LibraryUser("Alice", "alice@example.com");
        user.setFineBalance(10.0);
        String str = user.toString();
        
        assertTrue(str.contains("Alice"));
        assertTrue(str.contains("alice@example.com"));
        assertTrue(str.contains("10.0"));
    }
}
