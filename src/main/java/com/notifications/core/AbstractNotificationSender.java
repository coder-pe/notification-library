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

import com.notifications.exception.NotificationException;
import com.notifications.exception.SendException;
import com.notifications.exception.ValidationException;

/**
 * Abstract base class for notification senders that implements the Template Method pattern.
 *
 * <p>Subclasses only need to implement three methods:</p>
 * <ul>
 *   <li>{@link #getChannel()} - return the channel identifier</li>
 *   <li>{@link #validate(Notification)} - perform channel-specific validation</li>
 *   <li>{@link #doSend(Notification)} - perform the actual send via the provider</li>
 * </ul>
 *
 * <p>The {@link #send(Notification)} method handles type casting, validation, sending
 * and error wrapping in a consistent way across all channels.</p>
 *
 * @param <T> the specific notification type this sender handles
 */
public abstract class AbstractNotificationSender<T extends Notification> implements NotificationSender {

    private final Class<T> notificationType;

    protected AbstractNotificationSender(Class<T> notificationType) {
        this.notificationType = notificationType;
    }

    /**
     * Sends a notification through this channel.
     *
     * <p>Template method that orchestrates: type check, validation, send, error wrapping.</p>
     *
     * @param notification the notification to send
     * @return result indicating success
     * @throws ValidationException if the notification is invalid
     * @throws SendException if the provider fails during sending
     */
    @Override
    public final NotificationResult send(Notification notification) {
        T typed = castNotification(notification);
        validate(typed);
        try {
            doSend(typed);
            return NotificationResult.success(getChannel());
        } catch (NotificationException e) {
            throw e;
        } catch (Exception e) {
            throw new SendException("Failed to send via " + getChannel(), e);
        }
    }

    /**
     * Validates the notification data before sending. Subclasses implement
     * channel-specific validation rules.
     *
     * @param notification the typed notification to validate
     * @throws ValidationException if validation fails
     */
    protected abstract void validate(T notification);

    /**
     * Performs the actual send operation via the channel's provider.
     *
     * @param notification the validated, typed notification to send
     */
    protected abstract void doSend(T notification);

    /**
     * Validates that a string field is not null or blank.
     *
     * @param value the value to check
     * @param fieldName the field name for the error message
     * @throws ValidationException if the value is null or blank
     */
    protected void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be empty");
        }
    }

    @SuppressWarnings("unchecked")
    private T castNotification(Notification notification) {
        if (!notificationType.isInstance(notification)) {
            throw new ValidationException(
                    "Expected " + notificationType.getSimpleName()
                            + " but got " + notification.getClass().getSimpleName());
        }
        return (T) notification;
    }
}
