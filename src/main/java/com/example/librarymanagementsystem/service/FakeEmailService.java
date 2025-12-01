package com.example.librarymanagementsystem.service;

public class FakeEmailService implements EmailService {
    private String lastSentMessage;

    @Override
    public void sendEmail(String to, String subject, String body) {
        lastSentMessage = subject + "\n" + body;
    }

    public String getLastSentMessage() {
        return lastSentMessage;
    }
}
