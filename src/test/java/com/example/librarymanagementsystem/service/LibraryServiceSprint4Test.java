package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceSprint4Test {

    private LibraryService service;
    private MockEmailService mockEmailService;

    @BeforeEach
    void setUp() {
        mockEmailService = new MockEmailService();
        service = new LibraryService(mockEmailService);
        boolean loggedIn = service.login("hods", "123");
        assertTrue(loggedIn);
        service.addUser(new LibraryUser("Alice1", "alice1@example.com"));
        service.addUser(new LibraryUser("Alice2", "alice2@example.com"));

    }

    @Test
    void cannotBorrowIfUserHasOverdueBooks() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice1", "ISBN-A", borrowDate);

        // Simulate overdue
        LocalDate overdueDate = borrowDate.plusDays(29);

        assertFalse(service.canBorrowLibraryUser("Alice1", overdueDate),
                "User should not be able to borrow with overdue books");

        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("Alice1", "ISBN-B", overdueDate));
    }

    @Test
    void cannotBorrowIfUserHasUnpaidFines() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice1", "ISBN-A", borrowDate);

        // Move forward to accrue fines
        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        assertFalse(service.canBorrowLibraryUser("Alice1", overdueDate),
                "User should not be able to borrow with unpaid fines");

        assertThrows(IllegalStateException.class,
                () -> service.borrowBook("Alice1", "ISBN-B", overdueDate));
    }

    @Test
    void canBorrowAfterPayingAllFinesAndReturningOverdueBooks() throws MessagingException {
        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Alice1", "ISBN-A", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        double fine = service.getFineBalance("Alice1");
        assertTrue(fine > 0);

        // Pay all fines
        service.payFine("Alice1", fine);
        assertEquals(0.0, service.getFineBalance("Alice1"));

        // Return the overdue book before borrowing again
        service.returnBook("ISBN-A", overdueDate);

        // Now user should be allowed to
        assertTrue(service.canBorrowLibraryUser("Alice1", overdueDate),
                "User should be allowed to borrow after paying fines and returning overdue books");

        Loan loan = service.borrowBook("Alice1", "ISBN-B", overdueDate);
        assertEquals("ISBN-B", loan.getBook().getIsbn());
    }

    @Test
    void cannotUnregisterUserWithActiveLoans() throws Exception {
        service.addBook("Book A", "Author A", "ISBN-A");
        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Bob1", "ISBN-A", borrowDate);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.unregisterUser("Bob1"));
        assertTrue(ex.getMessage().contains("active loans"));
    }

    @Test
    void cannotUnregisterUserWithUnpaidFines() throws Exception {
        service.login("hods", "123"); // الأدمن

        service.addBook("Book B", "Author B", "ISBN-B");

        LocalDate borrowDate = LocalDate.of(2025, 1, 1);
        service.borrowBook("Charlie", "ISBN-B", borrowDate);

        LocalDate overdueDate = borrowDate.plusDays(35);
        service.updateFines(overdueDate);

        service.returnBook("ISBN-B", overdueDate);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.unregisterUser("Charlie"));

        assertEquals("Cannot unregister user with unpaid fines", ex.getMessage());
    }




    @Test
    void canUnregisterUserWithoutLoansOrFines() {
        service.getOrCreateUser("Diana"); // user with no loans or fines
        assertDoesNotThrow(() -> service.unregisterUser("Diana"));
    }

    @Test
    void cannotUnregisterNonExistentUser() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> service.unregisterUser("Ghost"));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void cannotUnregisterWithoutAdminLogin() {
        service.logout();
        service.getOrCreateUser("Eve");
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.unregisterUser("Eve"));
        assertTrue(ex.getMessage().contains("Admin must be logged in"));
    }

}
