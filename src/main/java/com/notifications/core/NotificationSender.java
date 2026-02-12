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

/**
 * Strategy interface for sending notifications through a specific channel.
 *
 * <p>Each channel (email, SMS, push, Slack) provides its own implementation.
 * Use {@link AbstractNotificationSender} as the base class for implementations.</p>
 *
 * @see AbstractNotificationSender
 */
public interface NotificationSender {

    /** Returns the channel identifier (e.g. "email", "sms", "push", "slack"). */
    String getChannel();

    /**
     * Sends a notification through this channel.
     *
     * @param notification the notification to send
     * @return result indicating success or failure
     * @throws com.notifications.exception.ValidationException if the notification data is invalid
     * @throws com.notifications.exception.SendException if the provider fails during sending
     */
    NotificationResult send(Notification notification);
}
