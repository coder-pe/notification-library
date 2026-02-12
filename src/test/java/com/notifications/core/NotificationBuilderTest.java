/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.core;

import com.notifications.channel.email.EmailNotification;
import com.notifications.channel.push.PushNotification;
import com.notifications.channel.slack.SlackNotification;
import com.notifications.channel.sms.SmsNotification;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationBuilderTest {

    @Test
    void baseNotification_buildsCorrectly() {
        Notification notification = Notification.builder()
                .recipient("user@example.com")
                .message("Hello")
                .channels(List.of("email", "sms"))
                .build();

        assertEquals("user@example.com", notification.getRecipient());
        assertEquals("Hello", notification.getMessage());
        assertEquals(List.of("email", "sms"), notification.getChannels());
    }

    @Test
    void baseNotification_noChannels_returnsEmptyList() {
        Notification notification = Notification.builder()
                .recipient("user@example.com")
                .message("Hello")
                .build();

        assertTrue(notification.getChannels().isEmpty());
    }

    @Test
    void baseNotification_nullRecipient_throwsNPE() {
        assertThrows(NullPointerException.class, () ->
                Notification.builder().message("Hello").build());
    }

    @Test
    void baseNotification_nullMessage_throwsNPE() {
        assertThrows(NullPointerException.class, () ->
                Notification.builder().recipient("user").build());
    }

    @Test
    void emailNotification_buildsWithAllFields() {
        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Subject")
                .message("Body")
                .cc(List.of("cc1@example.com", "cc2@example.com"))
                .bcc(List.of("bcc@example.com"))
                .contentType("text/html")
                .build();

        assertEquals("user@example.com", email.getRecipient());
        assertEquals("sender@example.com", email.getFrom());
        assertEquals("Subject", email.getSubject());
        assertEquals("Body", email.getMessage());
        assertEquals(List.of("cc1@example.com", "cc2@example.com"), email.getCc());
        assertEquals(List.of("bcc@example.com"), email.getBcc());
        assertEquals("text/html", email.getContentType());
    }

    @Test
    void emailNotification_defaultContentType_isTextPlain() {
        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Subject")
                .message("Body")
                .build();

        assertEquals("text/plain", email.getContentType());
    }

    @Test
    void emailNotification_noCcBcc_returnsEmptyLists() {
        EmailNotification email = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Subject")
                .message("Body")
                .build();

        assertTrue(email.getCc().isEmpty());
        assertTrue(email.getBcc().isEmpty());
    }

    @Test
    void smsNotification_buildsCorrectly() {
        SmsNotification sms = SmsNotification.builder()
                .recipient("+1234567890")
                .phoneNumber("+1234567890")
                .message("Hello SMS")
                .build();

        assertEquals("+1234567890", sms.getRecipient());
        assertEquals("+1234567890", sms.getPhoneNumber());
        assertEquals("Hello SMS", sms.getMessage());
    }

    @Test
    void pushNotification_buildsWithAllFields() {
        Map<String, String> data = Map.of("key", "value");
        PushNotification push = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("device-token")
                .title("Alert")
                .message("You have a new alert")
                .data(data)
                .build();

        assertEquals("user-123", push.getRecipient());
        assertEquals("device-token", push.getDeviceToken());
        assertEquals("Alert", push.getTitle());
        assertEquals("You have a new alert", push.getMessage());
        assertEquals(data, push.getData());
    }

    @Test
    void pushNotification_noData_returnsEmptyMap() {
        PushNotification push = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("device-token")
                .title("Alert")
                .message("Hello")
                .build();

        assertTrue(push.getData().isEmpty());
    }

    @Test
    void slackNotification_buildsCorrectly() {
        SlackNotification slack = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("#general")
                .message("*Bold* message")
                .build();

        assertEquals("#general", slack.getRecipient());
        assertEquals("https://hooks.slack.com/services/T00/B00/xxx", slack.getWebhookUrl());
        assertEquals("#general", slack.getSlackChannel());
        assertEquals("*Bold* message", slack.getMessage());
    }
}
