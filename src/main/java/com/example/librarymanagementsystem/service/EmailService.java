package com.example.librarymanagementsystem.service;

/**
 * Abstraction for sending emails.
 */
public interface EmailService {
    void sendEmail(String to, String subject, String body) throws jakarta.mail.MessagingException;
}

