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
 * Immutable result of a notification send attempt.
 *
 * <p>Created via static factory methods:</p>
 * <ul>
 *   <li>{@link #success(String)} - for successful sends</li>
 *   <li>{@link #failure(String, String)} - for failed sends with an error message</li>
 * </ul>
 */
public class NotificationResult {

    private final boolean success;
    private final String channel;
    private final String message;

    private NotificationResult(boolean success, String channel, String message) {
        this.success = success;
        this.channel = channel;
        this.message = message;
    }

    /** Creates a success result for the given channel. */
    public static NotificationResult success(String channel) {
        return new NotificationResult(true, channel, "Sent successfully");
    }

    /** Creates a failure result for the given channel with an error message. */
    public static NotificationResult failure(String channel, String message) {
        return new NotificationResult(false, channel, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getChannel() {
        return channel;
    }

    public String getMessage() {
        return message;
    }
}
