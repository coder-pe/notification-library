/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.channel.push;

import com.notifications.core.Notification;

import java.util.Collections;
import java.util.Map;

/**
 * Push notification with device token, title and optional data payload.
 *
 * <pre>{@code
 * PushNotification push = PushNotification.builder()
 *     .recipient("user-123")
 *     .deviceToken("fcm-token-abc")
 *     .title("New Order")
 *     .message("Your order #456 has shipped")
 *     .data(Map.of("orderId", "456", "action", "track"))
 *     .build();
 * }</pre>
 */
public class PushNotification extends Notification {

    private final String deviceToken;
    private final String title;
    private final Map<String, String> data;

    private PushNotification(Builder builder) {
        super(builder);
        this.deviceToken = builder.deviceToken;
        this.title = builder.title;
        this.data = builder.data != null ? Map.copyOf(builder.data) : Collections.emptyMap();
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public String getTitle() {
        return title;
    }

    /** Returns the data payload, or an empty map if none. */
    public Map<String, String> getData() {
        return data;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends Notification.Builder<Builder> {
        private String deviceToken;
        private String title;
        private Map<String, String> data;

        public Builder deviceToken(String deviceToken) {
            this.deviceToken = deviceToken;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /** Sets optional key-value data payload for the push notification. */
        public Builder data(Map<String, String> data) {
            this.data = data;
            return this;
        }

        @Override
        public PushNotification build() {
            return new PushNotification(this);
        }
    }
}
