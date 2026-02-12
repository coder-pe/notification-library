/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.channel;

import com.notifications.channel.email.EmailNotification;
import com.notifications.channel.email.EmailProvider;
import com.notifications.channel.email.EmailSender;
import com.notifications.core.Notification;
import com.notifications.core.NotificationResult;
import com.notifications.exception.SendException;
import com.notifications.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailSenderTest {

    @Mock
    private EmailProvider provider;

    private EmailSender sender;

    @BeforeEach
    void setUp() {
        sender = new EmailSender(provider);
    }

    @Test
    void getChannel_returnsEmail() {
        assertEquals("email", sender.getChannel());
    }

    @Test
    void send_validEmail_succeeds() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Test Subject")
                .message("Hello World")
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("email", result.getChannel());
        verify(provider).sendEmail("sender@example.com", "user@example.com",
                "Test Subject", "Hello World", "text/plain");
    }

    @Test
    void send_htmlEmail_passesContentType() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("HTML Email")
                .message("<h1>Hello</h1>")
                .contentType("text/html")
                .build();

        sender.send(notification);

        verify(provider).sendEmail("sender@example.com", "user@example.com",
                "HTML Email", "<h1>Hello</h1>", "text/html");
    }

    @Test
    void send_wrongNotificationType_throwsValidationException() {
        Notification notification = Notification.builder()
                .recipient("user@example.com")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyRecipient_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("")
                .from("sender@example.com")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_invalidRecipientEmail_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("not-an-email")
                .from("sender@example.com")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyFrom_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_invalidFromEmail_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("bad-email")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptySubject_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyMessage_throwsValidationException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Test")
                .message("")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_providerThrows_throwsSendException() {
        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Test")
                .message("Hello")
                .build();

        doThrow(new RuntimeException("SMTP error")).when(provider)
                .sendEmail(anyString(), anyString(), anyString(), anyString(), anyString());

        assertThrows(SendException.class, () -> sender.send(notification));
    }
}
