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

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base notification model containing recipient, message and target channels.
 *
 * <p>Channel-specific subclasses add their own fields (e.g. {@code subject} for email,
 * {@code phoneNumber} for SMS). Use the fluent builder to construct instances:</p>
 * <pre>{@code
 * Notification n = Notification.builder()
 *     .recipient("user@example.com")
 *     .message("Hello")
 *     .channels(List.of("email", "sms"))
 *     .build();
 * }</pre>
 */
public class Notification {

    private final String recipient;
    private final String message;
    private final List<String> channels;

    protected Notification(Builder<?> builder) {
        this.recipient = Objects.requireNonNull(builder.recipient, "recipient must not be null");
        this.message = Objects.requireNonNull(builder.message, "message must not be null");
        this.channels = builder.channels != null ? List.copyOf(builder.channels) : Collections.emptyList();
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessage() {
        return message;
    }

    /** Returns the list of target channel names, or an empty list if none specified. */
    public List<String> getChannels() {
        return channels;
    }

    /**
     * Generic builder supporting inheritance via self-type parameter.
     *
     * @param <T> the concrete builder type for fluent method chaining
     */
    @SuppressWarnings("unchecked")
    public static class Builder<T extends Builder<T>> {
        private String recipient;
        private String message;
        private List<String> channels;

        public T recipient(String recipient) {
            this.recipient = recipient;
            return (T) this;
        }

        public T message(String message) {
            this.message = message;
            return (T) this;
        }

        public T channels(List<String> channels) {
            this.channels = channels;
            return (T) this;
        }

        public Notification build() {
            return new Notification(this);
        }
    }

    public static Builder<?> builder() {
        return new Builder<>();
    }
}
