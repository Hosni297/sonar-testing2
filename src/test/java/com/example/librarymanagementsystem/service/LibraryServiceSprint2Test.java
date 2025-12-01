package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceSprint2Test {

    private LibraryService service;
    private MockEmailService mockEmailService;

    @BeforeEach
    void setUp() {
        // 1) create mock email service
        mockEmailService = new MockEmailService();

        // 2) inject it into LibraryService
        service = new LibraryService(mockEmailService);

        // 3) login as default admin
        boolean loggedIn = service.login("hods", "123");
        assertTrue( loggedIn, "Admin should be logged in for tests" );
        service.addUser(new LibraryUser("Alice1", "alice1@example.com"));
        service.addUser(new LibraryUser("Alice2", "alice2@example.com"));
    }



    @Test
    void borrowBookShouldCreateLoanFor28Days() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate today = LocalDate.of(2025, 1, 1);
        Loan loan = service.borrowBook("Alice", "ISBN-111", today);

        assertEquals("ISBN-111", loan.getBook().getIsbn());
        assertEquals(today.plusDays(28), loan.getDueDate());
        assertFalse(loan.isReturned());
    }

    @Test
    void borrowBookShouldFailIfAdminNotLoggedIn() {
        service.logout();

        LocalDate today = LocalDate.of(2025, 1, 1);

        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("Alice", "ISBN-111", today),
                "Borrowing should fail if admin is not logged in");
    }


    @Test
    void borrowBookShouldFailIfBookDoesNotExist() {
        LocalDate today = LocalDate.of(2025, 1, 1);

        assertThrows(NoSuchElementException.class,
                () -> service.borrowBook("Alice", "MISSING-ISBN", today));
    }

    @Test
    void cannotBorrowBookThatIsAlreadyBorrowed() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate today = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-111", today);

        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("Bob", "ISBN-111", today.plusDays(1)),
                "Should not be able to borrow a book already on active loan");
    }

    @Test
    void returnBookShouldMarkLoanAsReturned() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        Loan loan = service.borrowBook("Alice", "ISBN-111", borrowDate);

        assertFalse(loan.isReturned());

        LocalDate returnDate = borrowDate.plusDays(5);
        service.returnBook("ISBN-111", returnDate);

        List<Loan> activeLoans = service.getActiveLoans();
        assertTrue(activeLoans.isEmpty(), "No active loans after returning");

        // original loan should now be marked as returned
        assertTrue(loan.isReturned());
        assertEquals(returnDate, loan.getReturnDate());
    }

    @Test
    void returnBookShouldFailIfNoActiveLoanForIsbn() {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate today = LocalDate.of(2025, 1, 1);

        assertThrows(NoSuchElementException.class,
                () -> service.returnBook("ISBN-111", today),
                "No active loan for this ISBN");
    }

    @Test
    void getActiveLoansShouldReturnOnlyNotReturnedLoans() throws MessagingException {
        service.addBook("Book A", "Author", "ISBN-A");
        service.addBook("Book B", "Author", "ISBN-B");

        LocalDate today = LocalDate.of(2025, 1, 1);
        Loan loanA = service.borrowBook("Alice", "ISBN-A", today);
        Loan loanB = service.borrowBook("Bob", "ISBN-B", today);

        // return one of them
        service.returnBook("ISBN-A", today.plusDays(2));

        List<Loan> activeLoans = service.getActiveLoans();
        assertEquals(1, activeLoans.size());
        assertEquals("ISBN-B", activeLoans.get(0).getBook().getIsbn());
        assertFalse(loanB.isReturned());
        assertTrue(loanA.isReturned());
    }

    @Test
    void overdueLoansShouldBeDetectedAfter29PlusDays() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-111", borrowDate);

        LocalDate beforeOverdue = borrowDate.plusDays(28);
        LocalDate overdueDate = borrowDate.plusDays(29); // > 28 days

        assertTrue(service.getOverdueLoans(beforeOverdue).isEmpty(),
                "Should not be overdue on day 28");
        assertEquals(1, service.getOverdueLoans(overdueDate).size(),
                "Should be overdue on day 29+");
    }

    @Test
    void updateFinesShouldComputeFinesBasedOnOverdueLoans() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);

        service.borrowBook("Alice", "ISBN-111", borrowDate);

        // 3 days overdue
        LocalDate today = borrowDate.plusDays(28 + 3);
        service.updateFines(today);

        double fine = service.getFineBalance("Alice");
        // DAILY_FINE_RATE = 1.0, so fine should be 3.0
        assertEquals(30.0, fine);
    }

    @Test
    void userWithOutstandingFineCannotBorrow() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");
        service.addBook("Clean Coder", "Robert C. Martin", "ISBN-222");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-111", borrowDate);

        // Move time forward so Alice has fines
        LocalDate overdueDate = borrowDate.plusDays(28 + 5);
        service.updateFines(overdueDate);

        assertFalse(service.canBorrowLibraryUser("Alice", LocalDate.now()),
                "User with unpaid fines should not be allowed to borrow");

        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("Alice", "ISBN-222", overdueDate),
                "Borrowing should be blocked if user has outstanding fines");
    }

    @Test
    void userCanBorrowAgainAfterPayingFullFine() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");
        service.addBook("Clean Coder", "Robert C. Martin", "ISBN-222");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice1", "ISBN-111", borrowDate);

        // Move to overdue
        LocalDate overdueDate = borrowDate.plusDays(28 + 5);
        service.updateFines(overdueDate);

        double fine = service.getFineBalance("Alice1");
        assertTrue(fine > 0.0);

        // Pay full fine
        service.payFine("Alice1", fine);
        assertEquals(0.0, service.getFineBalance("Alice1"));

        // Return the overdue book
        service.returnBook("ISBN-111", overdueDate);

        assertTrue(service.canBorrowLibraryUser("Alice1", overdueDate));
        Loan newLoan = service.borrowBook("Alice1", "ISBN-222", overdueDate);

        assertEquals("ISBN-222", newLoan.getBook().getIsbn());
    }


    @Test
    void payFinePartialShouldReduceFineButStillBlockBorrowUntilZero() throws MessagingException {
        service.addBook("Clean Code", "Robert C. Martin", "ISBN-111");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice", "ISBN-111", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(28 + 4); // 4 days overdue
        service.updateFines(overdueDate);

        double fine = service.getFineBalance("Alice");
        assertEquals(40.0, fine);

        // Pay only part
        service.payFine("Alice", 20.0);
        assertEquals(20.0, service.getFineBalance("Alice"));

        // Still should NOT be allowed to borrow
        assertFalse(service.canBorrowLibraryUser("Alice", LocalDate.now()));
    }

    @Test
    void payFineRejectsInvalidAmountsThroughServiceToo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.payFine("Alice", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.payFine("Alice", -5.0));
    }
}
