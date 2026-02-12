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

import com.notifications.channel.sms.SmsNotification;
import com.notifications.channel.sms.SmsProvider;
import com.notifications.channel.sms.SmsSender;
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
class SmsSenderTest {

    @Mock
    private SmsProvider provider;

    private SmsSender sender;

    @BeforeEach
    void setUp() {
        sender = new SmsSender(provider);
    }

    @Test
    void getChannel_returnsSms() {
        assertEquals("sms", sender.getChannel());
    }

    @Test
    void send_validSms_succeeds() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .phoneNumber("+1234567890")
                .message("Hello SMS")
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("sms", result.getChannel());
        verify(provider).sendSms("+1234567890", "Hello SMS");
    }

    @Test
    void send_wrongNotificationType_throwsValidationException() {
        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyPhoneNumber_throwsValidationException() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_invalidPhoneFormat_throwsValidationException() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("123456")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_phoneWithoutPlus_throwsValidationException() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("1234567890")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyMessage_throwsValidationException() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("+1234567890")
                .message("")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_messageExceeds160Chars_throwsValidationException() {
        String longMessage = "a".repeat(161);
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("+1234567890")
                .message(longMessage)
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_messageExactly160Chars_succeeds() {
        String exactMessage = "a".repeat(160);
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("+1234567890")
                .message(exactMessage)
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
    }

    @Test
    void send_providerThrows_throwsSendException() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("someone")
                .phoneNumber("+1234567890")
                .message("Hello")
                .build();

        doThrow(new RuntimeException("Network error")).when(provider)
                .sendSms(anyString(), anyString());

        assertThrows(SendException.class, () -> sender.send(notification));
    }
}
