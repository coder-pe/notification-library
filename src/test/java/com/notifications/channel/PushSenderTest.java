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

import com.notifications.channel.push.PushNotification;
import com.notifications.channel.push.PushProvider;
import com.notifications.channel.push.PushSender;
import com.notifications.core.Notification;
import com.notifications.core.NotificationResult;
import com.notifications.exception.SendException;
import com.notifications.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PushSenderTest {

    @Mock
    private PushProvider provider;

    private PushSender sender;

    @BeforeEach
    void setUp() {
        sender = new PushSender(provider);
    }

    @Test
    void getChannel_returnsPush() {
        assertEquals("push", sender.getChannel());
    }

    @Test
    void send_validPush_succeeds() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("abc-device-token-xyz")
                .title("New Message")
                .message("You have a new message")
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("push", result.getChannel());
        verify(provider).sendPush("abc-device-token-xyz", "New Message",
                "You have a new message", Map.of());
    }

    @Test
    void send_withDataPayload_passesData() {
        Map<String, String> data = Map.of("orderId", "123", "action", "view");
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("abc-device-token-xyz")
                .title("Order Update")
                .message("Your order is ready")
                .data(data)
                .build();

        sender.send(notification);

        verify(provider).sendPush("abc-device-token-xyz", "Order Update",
                "Your order is ready", data);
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
    void send_emptyDeviceToken_throwsValidationException() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("")
                .title("Title")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_nullDeviceToken_throwsValidationException() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .title("Title")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyTitle_throwsValidationException() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("token")
                .title("")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyMessage_throwsValidationException() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("token")
                .title("Title")
                .message("")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_providerThrows_throwsSendException() {
        PushNotification notification = PushNotification.builder()
                .recipient("user-123")
                .deviceToken("token")
                .title("Title")
                .message("Hello")
                .build();

        doThrow(new RuntimeException("Push service down")).when(provider)
                .sendPush(anyString(), anyString(), anyString(), anyMap());

        assertThrows(SendException.class, () -> sender.send(notification));
    }
}
