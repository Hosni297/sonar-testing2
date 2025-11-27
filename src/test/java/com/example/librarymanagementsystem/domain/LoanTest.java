package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void constructorShouldSetFieldsAndDueDateAfter28Days() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        assertSame(book, loan.getBook());
        assertSame(user, loan.getBorrower());
        assertEquals(borrowDate, loan.getBorrowDate());
        assertEquals(borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS), loan.getDueDate());
        assertFalse(loan.isReturned());
        assertNull(loan.getReturnDate());
    }

    @Test
    void markReturnedShouldSetReturnedTrueAndReturnDate() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);
        LocalDate returnDate = borrowDate.plusDays(10);

        loan.markReturned(returnDate);

        assertTrue(loan.isReturned());
        assertEquals(returnDate, loan.getReturnDate());
    }

    @Test
    void isOverdueShouldBeFalseBeforeOrOnDueDate() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        LocalDate dayBeforeDue = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS - 1);
        LocalDate dueDate = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS);

        assertFalse(loan.isOverdue(dayBeforeDue), "Not overdue one day before due date");
        assertFalse(loan.isOverdue(dueDate), "Not overdue on due date");
    }

    @Test
    void isOverdueShouldBeTrueAfterDueDateIfNotReturned() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        LocalDate dayAfterDue = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS + 1);

        assertTrue(loan.isOverdue(dayAfterDue), "Overdue after due date");
    }

    @Test
    void isOverdueShouldBeFalseIfAlreadyReturned() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);
        LocalDate returnDate = borrowDate.plusDays(10);
        loan.markReturned(returnDate);

        LocalDate laterDate = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS + 10);

        assertFalse(loan.isOverdue(laterDate), "Returned loans should never be overdue");
    }

    @Test
    void calculateFineShouldBeZeroWhenNotOverdue() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        LocalDate dueDate = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS);
        assertEquals(0.0, loan.calculateFine(dueDate, 1.0));
    }

    @Test
    void calculateFineShouldBeDaysOverdueTimesRate() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        // Overdue by 3 days
        LocalDate today = borrowDate.plusDays(Loan.BORROW_PERIOD_DAYS + 3);
        double fine = loan.calculateFine(today, 2.5); // rate = 2.5 per day

        assertEquals(3 * 2.5, fine);
    }

    @Test
    void calculateFineShouldThrowForNegativeRate() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);

        assertThrows(IllegalArgumentException.class,
                () -> loan.calculateFine(borrowDate.plusDays(50), -1.0));
    }
}
