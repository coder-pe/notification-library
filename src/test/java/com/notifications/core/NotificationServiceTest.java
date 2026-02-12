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
import com.notifications.channel.email.EmailSender;
import com.notifications.exception.NotificationException;
import com.notifications.registry.ChannelRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationSender emailSender;

    @Mock
    private NotificationSender smsSender;

    private ChannelRegistry registry;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry();
        service = new NotificationService(registry);
    }

    @Test
    void send_registeredChannel_delegatesToSender() {
        when(emailSender.getChannel()).thenReturn("email");
        when(emailSender.send(any())).thenReturn(NotificationResult.success("email"));
        registry.register(emailSender);

        EmailNotification notification = EmailNotification.builder()
                .recipient("user@example.com")
                .from("sender@example.com")
                .subject("Test")
                .message("Hello")
                .build();

        NotificationResult result = service.send("email", notification);

        assertTrue(result.isSuccess());
        verify(emailSender).send(notification);
    }

    @Test
    void send_unregisteredChannel_throwsNotificationException() {
        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .build();

        assertThrows(NotificationException.class, () -> service.send("unknown", notification));
    }

    @Test
    void sendAll_multipleChannels_sendsToAll() {
        when(emailSender.getChannel()).thenReturn("email");
        when(emailSender.send(any())).thenReturn(NotificationResult.success("email"));
        when(smsSender.getChannel()).thenReturn("sms");
        when(smsSender.send(any())).thenReturn(NotificationResult.success("sms"));
        registry.register(emailSender);
        registry.register(smsSender);

        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .channels(List.of("email", "sms"))
                .build();

        List<NotificationResult> results = service.sendAll(notification);

        assertEquals(2, results.size());
        assertTrue(results.get(0).isSuccess());
        assertTrue(results.get(1).isSuccess());
    }

    @Test
    void sendAll_noChannels_throwsNotificationException() {
        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .build();

        assertThrows(NotificationException.class, () -> service.sendAll(notification));
    }

    @Test
    void sendAll_oneChannelFails_returnsPartialResults() {
        when(emailSender.getChannel()).thenReturn("email");
        when(emailSender.send(any())).thenReturn(NotificationResult.success("email"));
        registry.register(emailSender);

        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .channels(List.of("email", "unknown"))
                .build();

        List<NotificationResult> results = service.sendAll(notification);

        assertEquals(2, results.size());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertEquals("unknown", results.get(1).getChannel());
    }

    @Test
    void sendAll_senderThrowsException_returnsFailureResult() {
        when(emailSender.getChannel()).thenReturn("email");
        when(emailSender.send(any())).thenThrow(new NotificationException("Email failed"));
        registry.register(emailSender);

        Notification notification = Notification.builder()
                .recipient("someone")
                .message("Hello")
                .channels(List.of("email"))
                .build();

        List<NotificationResult> results = service.sendAll(notification);

        assertEquals(1, results.size());
        assertFalse(results.get(0).isSuccess());
        assertTrue(results.get(0).getMessage().contains("Email failed"));
    }
}
