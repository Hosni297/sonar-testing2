package com.example.librarymanagementsystem.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void constructorShouldSetFieldsAndDueDateAfterItemDueDays() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        assertSame(book, loan.getBook());
        assertSame(user, loan.getBorrower());
        assertEquals(borrowDate, loan.getBorrowDate());
        assertEquals(borrowDate.plusDays(book.getDueDays()), loan.getDueDate()); // ✅ بدل BORROW_PERIOD_DAYS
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

        LocalDate dayBeforeDue = borrowDate.plusDays(book.getDueDays() - 1);
        LocalDate dueDate = borrowDate.plusDays(book.getDueDays());

        assertFalse(loan.isOverdue(dayBeforeDue), "Not overdue one day before due date");
        assertFalse(loan.isOverdue(dueDate), "Not overdue on due date");
    }

    @Test
    void isOverdueShouldBeTrueAfterDueDateIfNotReturned() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        LocalDate dayAfterDue = borrowDate.plusDays(book.getDueDays() + 1);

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

        LocalDate laterDate = borrowDate.plusDays(book.getDueDays() + 10);

        assertFalse(loan.isOverdue(laterDate), "Returned loans should never be overdue");
    }

    @Test
    void calculateFineShouldBeZeroWhenNotOverdue() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        LocalDate dueDate = borrowDate.plusDays(book.getDueDays());
        assertEquals(0.0, loan.calculateFine(dueDate, new BookFineStrategy()));
    }

    @Test
    void calculateFineShouldBeDaysOverdueTimesRate() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        Loan loan = new Loan(book, user, borrowDate);

        // Overdue by 3 days
        LocalDate today = borrowDate.plusDays(book.getDueDays() + 3);
        double fine = loan.calculateFine(today, new BookFineStrategy());

        assertEquals(30 * 1, fine); // BookFineStrategy = 10 NIS per day
    }

    @Test
    void calculateFineShouldThrowForNegativeStrategy() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);

        assertThrows(NullPointerException.class,
                () -> loan.calculateFine(borrowDate.plusDays(50), null));
    }

    @Test
    void constructorShouldThrowIfItemIsNull() {
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        
        assertThrows(NullPointerException.class,
                () -> new Loan(null, user, borrowDate));
    }

    @Test
    void constructorShouldThrowIfBorrowerIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        
        assertThrows(NullPointerException.class,
                () -> new Loan(book, null, borrowDate));
    }

    @Test
    void constructorShouldThrowIfBorrowDateIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        
        assertThrows(NullPointerException.class,
                () -> new Loan(book, user, null));
    }

    @Test
    void getItemShouldReturnItem() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertSame(book, loan.getItem());
    }

    @Test
    void getBookShouldReturnBookWhenItemIsBook() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertSame(book, loan.getBook());
    }

    @Test
    void getBookShouldThrowWhenItemIsNotBook() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(cd, user, borrowDate);
        
        assertThrows(IllegalStateException.class,
                () -> loan.getBook(),
                "Should throw when loan is not for a Book");
    }

    @Test
    void markReturnedShouldThrowIfReturnDateIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertThrows(NullPointerException.class,
                () -> loan.markReturned(null));
    }

    @Test
    void markReturnedShouldCallReturnItemOnItem() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        book.borrow();
        assertTrue(book.isBorrowed());
        
        loan.markReturned(borrowDate.plusDays(10));
        assertFalse(book.isBorrowed());
    }

    @Test
    void isOverdueShouldThrowIfTodayIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertThrows(NullPointerException.class,
                () -> loan.isOverdue(null));
    }

    @Test
    void calculateFineShouldThrowIfTodayIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertThrows(NullPointerException.class,
                () -> loan.calculateFine(null, new BookFineStrategy()));
    }

    @Test
    void calculateFineShouldReturnZeroWhenDaysOverdueIsZero() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        LocalDate dueDate = borrowDate.plusDays(book.getDueDays());
        assertEquals(0.0, loan.calculateFine(dueDate, new BookFineStrategy()));
    }

    @Test
    void calculateFineShouldWorkWithCDFineStrategy() {
        CD cd = new CD("CD-001", "Thriller", "Michael Jackson");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(cd, user, borrowDate);
        
        LocalDate overdueDate = borrowDate.plusDays(cd.getDueDays() + 3);
        double fine = loan.calculateFine(overdueDate, new CDFineStrategy());
        assertEquals(60.0, fine); // 3 days * 20.0
    }

    @Test
    void getOverdueDaysShouldReturnZeroWhenNotOverdue() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        LocalDate dueDate = borrowDate.plusDays(book.getDueDays());
        assertEquals(0, loan.getOverdueDays(dueDate));
    }

    @Test
    void getOverdueDaysShouldReturnCorrectDaysWhenOverdue() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        LocalDate overdueDate = borrowDate.plusDays(book.getDueDays() + 5);
        assertEquals(5, loan.getOverdueDays(overdueDate));
    }

    @Test
    void getOverdueDaysShouldReturnZeroWhenReturned() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        loan.markReturned(borrowDate.plusDays(10));
        LocalDate overdueDate = borrowDate.plusDays(book.getDueDays() + 5);
        assertEquals(0, loan.getOverdueDays(overdueDate));
    }

    @Test
    void getOverdueDaysShouldThrowIfTodayIsNull() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        assertThrows(NullPointerException.class,
                () -> loan.getOverdueDays(null));
    }

    @Test
    void toStringShouldContainItemTitleAndBorrowerName() {
        Book book = new Book("Clean Code", "Robert C. Martin", "ISBN-111");
        LibraryUser user = new LibraryUser("Alice");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = new Loan(book, user, borrowDate);
        
        String str = loan.toString();
        assertTrue(str.contains("Clean Code"));
        assertTrue(str.contains("Alice"));
        assertTrue(str.contains("borrowDate"));
        assertTrue(str.contains("dueDate"));
    }
}
