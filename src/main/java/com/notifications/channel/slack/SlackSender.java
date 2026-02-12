/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.channel.slack;

import com.notifications.core.AbstractNotificationSender;

/**
 * Sender implementation for the Slack channel.
 *
 * <p>Validates webhook URL, channel name and message, then delegates
 * sending to a {@link SlackProvider}. Messages can include Slack markdown.</p>
 */
public class SlackSender extends AbstractNotificationSender<SlackNotification> {

    private final SlackProvider provider;

    public SlackSender(SlackProvider provider) {
        super(SlackNotification.class);
        this.provider = provider;
    }

    @Override
    public String getChannel() {
        return "slack";
    }

    @Override
    protected void validate(SlackNotification slack) {
        requireNonBlank(slack.getWebhookUrl(), "Slack webhook URL");
        requireNonBlank(slack.getSlackChannel(), "Slack channel");
        requireNonBlank(slack.getMessage(), "Slack message");
    }

    @Override
    protected void doSend(SlackNotification slack) {
        provider.sendMessage(slack.getWebhookUrl(), slack.getSlackChannel(),
                slack.getMessage());
    }
}
