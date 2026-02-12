/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.exception;

/**
 * Thrown when a notification fails during the actual sending process.
 *
 * <p>This indicates the notification passed validation but the underlying
 * provider encountered an error (network failure, authentication error, etc.).</p>
 */
public class SendException extends NotificationException {

    public SendException(String message) {
        super(message);
    }

    public SendException(String message, Throwable cause) {
        super(message, cause);
    }
}
