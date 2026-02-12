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

import com.notifications.exception.ChannelNotFoundException;
import com.notifications.exception.NotificationException;
import com.notifications.registry.ChannelRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main entry point (Facade) for sending notifications.
 *
 * <p>Resolves the appropriate {@link NotificationSender} from the
 * {@link ChannelRegistry} and delegates sending. Supports single-channel
 * and multi-channel sends.</p>
 *
 * <pre>{@code
 * ChannelRegistry registry = new ChannelRegistry();
 * registry.register(new EmailSender(emailProvider));
 *
 * NotificationService service = new NotificationService(registry);
 * NotificationResult result = service.send("email", emailNotification);
 * }</pre>
 */
public class NotificationService {

    private final ChannelRegistry registry;

    public NotificationService(ChannelRegistry registry) {
        this.registry = registry;
    }

    /**
     * Sends a notification through a single channel.
     *
     * @param channel the channel identifier (e.g. "email")
     * @param notification the notification to send
     * @return result indicating success
     * @throws ChannelNotFoundException if no sender is registered for the channel
     * @throws com.notifications.exception.ValidationException if the notification data is invalid
     * @throws com.notifications.exception.SendException if the provider fails
     */
    public NotificationResult send(String channel, Notification notification) {
        NotificationSender sender = registry.getSender(channel)
                .orElseThrow(() -> new ChannelNotFoundException(channel));
        return sender.send(notification);
    }

    /**
     * Sends a notification through all channels specified in {@link Notification#getChannels()}.
     *
     * <p>Failures on individual channels are captured as {@link NotificationResult#failure}
     * entries rather than aborting the entire batch.</p>
     *
     * @param notification the notification (must have at least one channel)
     * @return unmodifiable list of results, one per channel
     * @throws NotificationException if no channels are specified
     */
    public List<NotificationResult> sendAll(Notification notification) {
        List<String> channels = notification.getChannels();
        if (channels.isEmpty()) {
            throw new NotificationException("No channels specified in notification");
        }

        List<NotificationResult> results = new ArrayList<>();
        for (String channel : channels) {
            try {
                results.add(send(channel, notification));
            } catch (NotificationException e) {
                results.add(NotificationResult.failure(channel, e.getMessage()));
            }
        }
        return Collections.unmodifiableList(results);
    }
}
