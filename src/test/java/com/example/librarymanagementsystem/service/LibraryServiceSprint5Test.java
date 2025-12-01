package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.*;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceSprint5Test {

    private LibraryService service;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new FakeEmailService();
        service = new LibraryService(emailService);

        service.login("hods", "123");

        service.addUser(new LibraryUser("Alice", "alice1@example.com"));
        service.addUser(new LibraryUser("Bob", "bob1@example.com"));

    }


    @Test
    void borrowCDShouldSetDueDateTo7Days() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");

        LocalDate today = LocalDate.of(2025, 1, 1);
        Loan loan = service.borrowCD("Alice", "CD-001", today);

        assertEquals(today.plusDays(7), loan.getDueDate());
        assertFalse(loan.isReturned());
        assertEquals("CD-001", loan.getItem().getId());
    }

    @Test
    void borrowCDShouldThrowIfCDNotFound() {
        LocalDate today = LocalDate.now();
        assertThrows(NoSuchElementException.class,
                () -> service.borrowCD("Alice", "CD-999", today));
    }

    @Test
    void borrowCDShouldThrowIfAlreadyBorrowed() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        LocalDate today = LocalDate.now();

        service.borrowCD("Alice", "CD-001", today);

        assertThrows(IllegalStateException.class,
                () -> service.borrowCD("Bob", "CD-001", today));
    }

    @Test
    void borrowCDShouldThrowIfUserHasUnpaidFine() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        service.addBook("Book1", "Author1", "ISBN-001");

        LocalDate borrowDate = LocalDate.now().minusDays(30);
        LibraryUser user = service.getOrCreateUser("Alice");
        Loan overdueLoan = new Loan(new Book("Book1", "Author1", "ISBN-001"), user, borrowDate);
        user.addLoan(overdueLoan);
        service.borrowBook("Bob", "ISBN-001", LocalDate.now());

        assertThrows(IllegalStateException.class,
                () -> service.borrowCD("Alice", "CD-001", LocalDate.now()));
    }

    @Test
    void borrowCDShouldThrowIfUserHasOverdueLoan() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        service.addBook("Book1", "Author1", "ISBN-001");

        LocalDate borrowDate = LocalDate.now().minusDays(30);
        LibraryUser user = service.getOrCreateUser("Alice");
        Loan overdueLoan = new Loan(new Book("Book1", "Author1", "ISBN-001"), user, borrowDate);
        user.addLoan(overdueLoan);

        assertThrows(IllegalStateException.class,
                () -> service.borrowCD("Alice", "CD-001", LocalDate.now()));
    }

    @Test
    void borrowCDShouldThrowIfAdminNotLoggedIn() {
        service.addCD("CD-001", "Thriller", "Michael Jackson");
        service.logout();

        LocalDate today = LocalDate.now();
        assertThrows(IllegalStateException.class,
                () -> service.borrowCD("Alice", "CD-001", today));
    }

    @Test
    void borrowCDShouldSendEmailConfirmation() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");

        LocalDate today = LocalDate.now();
        Loan loan = service.borrowCD("Alice", "CD-001", today);

        String lastEmail = ((FakeEmailService) emailService).getLastSentMessage();
        assertTrue(lastEmail.contains("Thriller"));
        assertTrue(lastEmail.contains("Due date"));
    }
    @Test
    void overdueBookFineShouldBe10PerDay() throws MessagingException {
        service.addBook("Book1", "Author1", "ISBN-001");

        LocalDate borrowDate = LocalDate.now().minusDays(30);
        service.borrowBook("Alice", "ISBN-001", borrowDate);

        service.updateFines(LocalDate.now());

        double fine = service.getFineBalance("Alice");
        assertEquals(20.0, fine);
    }


    @Test
    void overdueCDFineShouldBe20PerDay() throws MessagingException {
        service.addCD("CD-001", "Thriller", "Michael Jackson");

        LocalDate borrowDate = LocalDate.now().minusDays(10);
        service.borrowCD("Bob", "CD-001", borrowDate);

        service.updateFines(LocalDate.now());

        double fine = service.getFineBalance("Bob");
        assertEquals(60.0, fine);
    }


    @Test
    void noFineIfCDReturnedOnTime() {
        service.addCD("CD-002", "Back in Black", "AC/DC");

        LocalDate borrowDate = LocalDate.now().minusDays(5);
        LibraryUser user = service.getOrCreateUser("Charlie");
        Loan loan = new Loan(new CD("CD-002", "Back in Black", "AC/DC"), user, borrowDate);
        user.addLoan(loan);

        service.updateFines(LocalDate.now());

        double fine = service.getFineBalance("Charlie");
        assertEquals(0.0, fine);
    }

    @Test
    void multipleItemsFineShouldSumCorrectly() throws MessagingException {
        service.addBook("Book2", "Author2", "ISBN-002");
        service.addCD("CD-003", "Hybrid Theory", "Linkin Park");

        service.borrowBook("Dana", "ISBN-002", LocalDate.now().minusDays(29));

        service.borrowCD("Dana", "CD-003", LocalDate.now().minusDays(9));

        service.updateFines(LocalDate.now());

        double fine = service.getFineBalance("Dana");
        assertEquals(50.0, fine);
    }

    @Test
    void finesShouldSumAcrossBookAndCD() throws MessagingException {
        service.addBook("BookX", "AuthorX", "ISBN-X");
        service.addCD("CD-X", "Hybrid Theory", "Linkin Park");

        service.borrowBook("Dana", "ISBN-X", LocalDate.now().minusDays(29));

        service.borrowCD("Dana", "CD-X", LocalDate.now().minusDays(9));

        service.updateFines(LocalDate.now());

        double fine = service.getFineBalance("Dana");
        assertEquals(50.0, fine); // ✅ 10 + 40
    }

    @Test
    void reminderEmailShouldListAllOverdueItems() throws MessagingException {
        service.addBook("BookY", "AuthorY", "ISBN-Y");
        service.addCD("CD-Y", "Thriller", "Michael Jackson");

        service.borrowBook("Alice", "ISBN-Y", LocalDate.now().minusDays(30));
        service.borrowCD("Alice", "CD-Y", LocalDate.now().minusDays(10));

        service.updateFines(LocalDate.now());
        service.sendOverdueReminders(LocalDate.now());

        String lastEmail = ((FakeEmailService) emailService).getLastSentMessage();
        assertTrue(lastEmail.contains("BookY"));
        assertTrue(lastEmail.contains("CD-Y"));
        assertTrue(lastEmail.contains("Fine"));
    }

}
