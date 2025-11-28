package com.example.librarymanagementsystem.app;

import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.service.EmailService;
import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.service.SmtpEmailService;
import jakarta.mail.MessagingException;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // Configure SMTP email service
        String fromEmail = "h.badran456@gmail.com";   // your Gmail
        String password  = "sxsjgyzczhfuauzd";       // App Password (not your real Gmail password!)

        EmailService emailService = new SmtpEmailService(fromEmail, password);
        LibraryService libraryService = new LibraryService(emailService);

        // --- Admin login required before borrowing ---
        libraryService.login("hods", "123"); // default admin from LibraryService constructor

        // --- Add a book to the library ---
        libraryService.addBook("Clean Code", "Robert C. Martin", "9780132350884");

        // --- Borrow the book 30 days ago (so it's overdue today) ---
        try {
            libraryService.borrowBook("h.badran456@gmail.com", "9780132350884", LocalDate.now().minusDays(30));
        } catch (MessagingException e) {
            System.err.println("❌ Failed to send borrow confirmation: " + e.getMessage());
        }

        // --- Trigger overdue reminder ---
        try {
            libraryService.sendOverdueReminders(LocalDate.now());
            System.out.println("✅ Overdue reminder sent to h.badran456@gmail.com");
        } catch (MessagingException e) {
            System.err.println("❌ Failed to send overdue reminder: " + e.getMessage());
        }
    }
}
