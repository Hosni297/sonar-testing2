package com.example.librarymanagementsystem.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Simple mock email server that records sent messages in memory.
 * Use this in unit tests instead of real SMTP.
 */
public class MockEmailService implements EmailService {

    public static class EmailMessage {
        private final String to;
        private final String subject;
        private final String body;

        public EmailMessage(String to, String subject, String body) {
            this.to = Objects.requireNonNull(to, "to must not be null");
            this.subject = Objects.requireNonNull(subject, "subject must not be null");
            this.body = Objects.requireNonNull(body, "body must not be null");
        }

        public String getTo() {
            return to;
        }

        public String getSubject() {
            return subject;
        }

        public String getBody() {
            return body;
        }
    }

    private final List<EmailMessage> sentMessages = new ArrayList<>();

    @Override
    public void sendEmail(String to, String subject, String body) {
        sentMessages.add(new EmailMessage(to, subject, body));
    }

    public List<EmailMessage> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }

    public void clear() {
        sentMessages.clear();
    }
}
