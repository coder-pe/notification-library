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

import com.notifications.channel.slack.SlackNotification;
import com.notifications.channel.slack.SlackProvider;
import com.notifications.channel.slack.SlackSender;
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
class SlackSenderTest {

    @Mock
    private SlackProvider provider;

    private SlackSender sender;

    @BeforeEach
    void setUp() {
        sender = new SlackSender(provider);
    }

    @Test
    void getChannel_returnsSlack() {
        assertEquals("slack", sender.getChannel());
    }

    @Test
    void send_validSlack_succeeds() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("#general")
                .message("Hello Slack!")
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("slack", result.getChannel());
        verify(provider).sendMessage("https://hooks.slack.com/services/T00/B00/xxx",
                "#general", "Hello Slack!");
    }

    @Test
    void send_markdownMessage_succeeds() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#dev")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("#dev")
                .message("*Bold* and _italic_ message")
                .build();

        NotificationResult result = sender.send(notification);

        assertTrue(result.isSuccess());
        verify(provider).sendMessage(anyString(), anyString(), eq("*Bold* and _italic_ message"));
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
    void send_emptyWebhookUrl_throwsValidationException() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("")
                .slackChannel("#general")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_nullWebhookUrl_throwsValidationException() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .slackChannel("#general")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyChannel_throwsValidationException() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("")
                .message("Hello")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_emptyMessage_throwsValidationException() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("#general")
                .message("")
                .build();

        assertThrows(ValidationException.class, () -> sender.send(notification));
    }

    @Test
    void send_providerThrows_throwsSendException() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
                .slackChannel("#general")
                .message("Hello")
                .build();

        doThrow(new RuntimeException("Webhook error")).when(provider)
                .sendMessage(anyString(), anyString(), anyString());

        assertThrows(SendException.class, () -> sender.send(notification));
    }
}
