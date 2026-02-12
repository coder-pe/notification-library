/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.contract;

import com.notifications.channel.email.EmailNotification;
import com.notifications.channel.email.EmailProvider;
import com.notifications.channel.email.EmailSender;
import com.notifications.channel.sms.SmsNotification;
import com.notifications.channel.sms.SmsProvider;
import com.notifications.channel.sms.SmsSender;
import com.notifications.core.Notification;
import com.notifications.core.NotificationResult;
import com.notifications.core.NotificationService;
import com.notifications.exception.ChannelNotFoundException;
import com.notifications.exception.SendException;
import com.notifications.exception.ValidationException;
import com.notifications.registry.ChannelRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract tests that exercise the library exactly as a consumer would:
 * build notifications, register senders, send, and inspect results.
 * No mocking framework — uses simple lambda providers.
 */
class NotificationContractTest {

    private ChannelRegistry registry;
    private NotificationService service;

    private String lastEmailTo;
    private String lastSmsPhone;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry();

        EmailProvider emailProvider = (from, to, subject, body, contentType) -> lastEmailTo = to;
        SmsProvider smsProvider = (phone, message) -> lastSmsPhone = phone;

        registry.register(new EmailSender(emailProvider));
        registry.register(new SmsSender(smsProvider));
        service = new NotificationService(registry);
    }

    @Test
    void sendEmail_fullFlow_succeeds() {
        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("noreply@app.com")
                .subject("Welcome")
                .message("Thanks for joining.")
                .build();

        NotificationResult result = service.send("email", email);

        assertTrue(result.isSuccess());
        assertEquals("email", result.getChannel());
        assertEquals("user@example.com", lastEmailTo);
    }

    @Test
    void sendSms_fullFlow_succeeds() {
        SmsNotification sms = SmsNotification.builder()
                .recipient("+5215512345678")
                .phoneNumber("+5215512345678")
                .message("Your code is 1234")
                .build();

        NotificationResult result = service.send("sms", sms);

        assertTrue(result.isSuccess());
        assertEquals("sms", result.getChannel());
        assertEquals("+5215512345678", lastSmsPhone);
    }

    @Test
    void sendAll_multiChannel_collectsResults() {
        Notification notification = Notification.builder()
                .recipient("user@example.com")
                .message("Alert")
                .channels(List.of("email", "sms"))
                .build();

        List<NotificationResult> results = service.sendAll(notification);

        assertEquals(2, results.size());
        // email will fail validation (needs EmailNotification), sms will fail (needs SmsNotification)
        // This validates that sendAll handles partial failures gracefully
        for (NotificationResult r : results) {
            assertNotNull(r.getChannel());
            assertNotNull(r.getMessage());
        }
    }

    @Test
    void send_unregisteredChannel_throwsChannelNotFound() {
        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("noreply@app.com")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ChannelNotFoundException.class, () -> service.send("whatsapp", email));
    }

    @Test
    void send_invalidData_throwsValidationException() {
        EmailNotification email = EmailNotification.builder()
                .recipient("not-an-email")
                .from("noreply@app.com")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> service.send("email", email));
    }

    @Test
    void send_providerFails_throwsSendException() {
        EmailProvider failingProvider = (from, to, subject, body, ct) -> {
            throw new RuntimeException("SMTP connection refused");
        };
        ChannelRegistry failRegistry = new ChannelRegistry();
        failRegistry.register(new EmailSender(failingProvider));
        NotificationService failService = new NotificationService(failRegistry);

        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("noreply@app.com")
                .subject("Test")
                .message("Hello")
                .build();

        assertThrows(SendException.class, () -> failService.send("email", email));
    }

    @Test
    void registry_discoverSenders_doesNotFailWithNoProviders() {
        ChannelRegistry emptyRegistry = new ChannelRegistry();
        assertDoesNotThrow(emptyRegistry::discoverSenders);
    }
}
