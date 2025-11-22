package com.example.librarymanagementsystem.service;



import com.example.librarymanagementsystem.domain.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LibraryService (Sprint 1).
 */
class LibraryServiceTest {

    private LibraryService service;

    @BeforeEach
    void setUp() {
        service = new LibraryService();
    }

    // ---------- Login / Logout tests ----------

    @Test
    void loginWithValidCredentialsShouldSucceed() {
        boolean result = service.login("hods", "123");
        assertTrue(result, "Login should succeed with correct credentials");
        assertTrue(service.isAdminLoggedIn(), "Admin should be marked as logged in");
    }

    @Test
    void loginWithInvalidUsernameShouldFail() {
        boolean result = service.login("wrong", "123");
        assertFalse(result, "Login should fail with wrong username");
        assertFalse(service.isAdminLoggedIn(), "No admin should be logged in");
    }

    @Test
    void loginWithInvalidPasswordShouldFail() {
        boolean result = service.login("hods", "wrongpass");
        assertFalse(result, "Login should fail with wrong password");
        assertFalse(service.isAdminLoggedIn(), "No admin should be logged in");
    }

    @Test
    void logoutShouldClearLoggedInAdmin() {
        // first login
        assertTrue(service.login("hods", "123"));
        assertTrue(service.isAdminLoggedIn());

        // then logout
        service.logout();
        assertFalse(service.isAdminLoggedIn(), "Admin should not be logged in after logout");
    }

    // ---------- Book management tests ----------

    @Test
    void addBookWithoutLoginShouldThrowException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.addBook("Title", "Author", "ISBN123"),
                "addBook should not work without a logged-in admin"
        );
        assertEquals("Admin must be logged in to perform this action.", ex.getMessage());
    }

    @Test
    void addBookWithLoginShouldSucceedAndBeRetrievable() {
        // login first
        assertTrue(service.login("hods", "123"));

        service.addBook("Clean Code", "Robert C. Martin", "9780132350884");

        List<Book> allBooks = service.getAllBooks();
        assertEquals(1, allBooks.size(), "There should be exactly one book in the system");

        Book book = allBooks.get(0);
        assertEquals("Clean Code", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals("9780132350884", book.getIsbn());
    }

    @Test
    void getAllBooksShouldReturnUnmodifiableList() {
        assertTrue(service.login("hods", "123"));

        service.addBook("Book1", "Author1", "ISBN1");
        List<Book> books = service.getAllBooks();

        assertThrows(UnsupportedOperationException.class, () -> books.add(
                new Book("Hack", "Hacker", "HACK")
        ), "Returned list should be unmodifiable");
    }

    // ---------- Search tests ----------

    @Test
    void searchByTitleShouldReturnMatchingBooks() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");
        service.addBook("Code Complete", "Steve McConnell", "ISBN2");
        service.addBook("Design Patterns", "GoF", "ISBN3");

        List<Book> result = service.searchByTitle("Code");
        assertEquals(2, result.size(), "Should find 2 books that contain 'Code' in the title");
    }

    @Test
    void searchByTitleShouldBeCaseInsensitive() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");

        List<Book> result = service.searchByTitle("clean");
        assertEquals(1, result.size(), "Search by title should be case-insensitive");
    }

    @Test
    void searchByAuthorShouldReturnMatchingBooks() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");
        service.addBook("Clean Coder", "Robert C. Martin", "ISBN2");
        service.addBook("Domain-Driven Design", "Eric Evans", "ISBN3");

        List<Book> result = service.searchByAuthor("martin");
        assertEquals(2, result.size(), "Should find 2 books by author 'Robert C. Martin'");
    }

    @Test
    void searchByIsbnShouldReturnExactMatchOnly() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "1234");
        service.addBook("Something Else", "Another Author", "12345");

        List<Book> result = service.searchByIsbn("1234");
        assertEquals(1, result.size(), "Search by ISBN should match exactly one book");
        assertEquals("Clean Code", result.get(0).getTitle());
    }

    @Test
    void searchByIsbnShouldBeCaseInsensitive() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Some Book", "Author", "IsBn-01");

        List<Book> result = service.searchByIsbn("isbn-01");
        assertEquals(1, result.size(), "Search by ISBN should be case-insensitive");
    }

    @Test
    void searchOnEmptyLibraryShouldReturnEmptyLists() {
        List<Book> byTitle = service.searchByTitle("anything");
        List<Book> byAuthor = service.searchByAuthor("anything");
        List<Book> byIsbn = service.searchByIsbn("anything");

        assertTrue(byTitle.isEmpty());
        assertTrue(byAuthor.isEmpty());
        assertTrue(byIsbn.isEmpty());
    }



    // ---------- More login edge cases ----------

    @Test
    void loginTwiceShouldKeepAdminLoggedIn() {
        assertTrue(service.login("hods", "123"));
        assertTrue(service.isAdminLoggedIn());

        // login again with same credentials
        assertTrue(service.login("hods", "123"));
        assertTrue(service.isAdminLoggedIn(), "Admin should still be logged in after login again");
    }

    @Test
    void logoutWhenNoAdminLoggedInShouldBeSafe() {
        // nothing logged in initially
        assertFalse(service.isAdminLoggedIn());
        // should not throw
        service.logout();
        assertFalse(service.isAdminLoggedIn(), "Still no admin logged in after calling logout");
    }

    @Test
    void loginWithEmptyUsernameOrPasswordShouldFail() {
        assertFalse(service.login("", "123"));
        assertFalse(service.login("hods", ""));
        assertFalse(service.login("", ""));
    }
// ---------- Book addition edge cases ----------

    @Test
    void addMultipleBooksShouldStoreThemAll() {
        assertTrue(service.login("hods", "123"));

        service.addBook("Book A", "Author A", "ISBN-A");
        service.addBook("Book B", "Author B", "ISBN-B");
        service.addBook("Book C", "Author C", "ISBN-C");

        List<Book> all = service.getAllBooks();
        assertEquals(3, all.size());
    }

    @Test
    void addBookWithNullValuesShouldThrowNullPointerException() {
        assertTrue(service.login("hods", "123"));

        assertThrows(NullPointerException.class,
                () -> service.addBook(null, "Author", "ISBN-1"));
        assertThrows(NullPointerException.class,
                () -> service.addBook("Title", null, "ISBN-1"));
        assertThrows(NullPointerException.class,
                () -> service.addBook("Title", "Author", null));
    }

    @Test
    void addBooksWithDuplicateIsbnShouldBeAllowedOrHandled() {
        // ⚠️ Depends on your rule:
        // - If duplicates are allowed, we check that both exist.
        // - If you want to PREVENT duplicates, then change this to assertThrows.

        assertTrue(service.login("hods", "123"));

        service.addBook("First Title", "Author 1", "DUP-ISBN");
        service.addBook("Second Title", "Author 2", "DUP-ISBN");

        List<Book> books = service.searchByIsbn("DUP-ISBN");
        assertEquals(2, books.size(), "If duplicates are allowed, two books share the same ISBN");
    }


    // ---------- Search robustness ----------

    @Test
    void searchByTitleWithNoMatchesShouldReturnEmptyList() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");

        List<Book> result = service.searchByTitle("Java");
        assertTrue(result.isEmpty(), "No book title should match 'Java'");
    }

    @Test
    void searchByAuthorWithNoMatchesShouldReturnEmptyList() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");

        List<Book> result = service.searchByAuthor("Evans");
        assertTrue(result.isEmpty(), "No author should match 'Evans'");
    }

    @Test
    void searchByIsbnWithNoMatchesShouldReturnEmptyList() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "1234");

        List<Book> result = service.searchByIsbn("does-not-exist");
        assertTrue(result.isEmpty(), "No book should match a non-existing ISBN");
    }

    @Test
    void searchByTitleWithEmptyStringShouldReturnAllBooksOrNoneDependingOnPolicy() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");
        service.addBook("Code Complete", "Steve McConnell", "ISBN2");

        List<Book> result = service.searchByTitle("");

        // Decide your rule:
        // Option 1: empty string returns ALL books
        assertEquals(2, result.size());

        // Option 2: empty string returns NONE:
        // assertTrue(result.isEmpty());
    }

    @Test
    void searchByAuthorTrimsWhitespace() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Clean Code", "Robert C. Martin", "ISBN1");

        // If your implementation doesn't trim, you can update it or adjust test
        List<Book> result = service.searchByAuthor("  martin  ");
        assertEquals(1, result.size(), "Search by author should ignore leading/trailing spaces if trimmed");
    }


    // ---------- Behaviour after logout ----------

    @Test
    void addBookAfterLogoutShouldThrowException() {
        assertTrue(service.login("hods", "123"));
        service.logout();
        assertFalse(service.isAdminLoggedIn());

        assertThrows(IllegalStateException.class,
                () -> service.addBook("Title", "Author", "ISBN-X"));
    }

    @Test
    void searchShouldStillWorkAfterLogoutIfYourDesignAllowsIt() {
        // Decide a policy: is searching books only for admin or public?

        assertTrue(service.login("hods", "123"));
        service.addBook("Public Book", "Some Author", "PB-1");
        service.logout();

        // If search is allowed without admin:
        List<Book> result = service.searchByTitle("Public");
        assertEquals(1, result.size());

        // If search requires admin, then instead:
        // assertThrows(IllegalStateException.class,
        //         () -> service.searchByTitle("Public"));
    }


    @Test
    void getAllBooksShouldNotAllowRemoval() {
        assertTrue(service.login("hods", "123"));
        service.addBook("Book1", "Author1", "ISBN1");

        List<Book> books = service.getAllBooks();
        assertThrows(UnsupportedOperationException.class,
                () -> books.remove(0), "Should not allow removing from returned list");
    }

}

