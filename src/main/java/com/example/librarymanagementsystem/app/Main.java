package com.example.librarymanagementsystem.app;



import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.domain.Book;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Library System (Sprint 1 demo)");
        System.out.print("Username: ");
        String user = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();

        if (!service.login(user, pass)) {
            System.out.println("Invalid credentials.");
            return;
        }

        System.out.println("Login successful!");

        service.addBook("Clean Code", "Robert C. Martin", "9780132350884");
        service.addBook("Effective Java", "Joshua Bloch", "9780134685991");

        System.out.print("Search by title: ");
        String titleQuery = scanner.nextLine();

        List<Book> results = service.searchByTitle(titleQuery);
        System.out.println("Search results:");
        for (Book b : results) {
            System.out.println(" - " + b);
        }

        service.logout();
        System.out.println("Logged out.");
    }
}
