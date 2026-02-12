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
 * Thrown when attempting to send through a channel that has no registered sender.
 */
public class ChannelNotFoundException extends NotificationException {

    private final String channel;

    public ChannelNotFoundException(String channel) {
        super("No sender registered for channel: " + channel);
        this.channel = channel;
    }

    /** Returns the channel name that was not found. */
    public String getChannel() {
        return channel;
    }
}
