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

import com.notifications.core.AbstractNotificationSender;

/**
 * Sender implementation for the push notification channel.
 *
 * <p>Validates device token, title and message, then delegates sending
 * (including the optional data payload) to a {@link PushProvider}.</p>
 */
public class PushSender extends AbstractNotificationSender<PushNotification> {

    private final PushProvider provider;

    public PushSender(PushProvider provider) {
        super(PushNotification.class);
        this.provider = provider;
    }

    @Override
    public String getChannel() {
        return "push";
    }

    @Override
    protected void validate(PushNotification push) {
        requireNonBlank(push.getDeviceToken(), "Device token");
        requireNonBlank(push.getTitle(), "Push notification title");
        requireNonBlank(push.getMessage(), "Push notification message");
    }

    @Override
    protected void doSend(PushNotification push) {
        provider.sendPush(push.getDeviceToken(), push.getTitle(),
                push.getMessage(), push.getData());
    }
}
