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
 * Thrown when notification data fails validation before sending.
 *
 * <p>Examples: invalid email format, phone number not in E.164 format,
 * SMS message exceeding 160 characters, missing required fields.</p>
 */
public class ValidationException extends NotificationException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
