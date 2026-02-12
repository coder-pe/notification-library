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

import com.notifications.core.Notification;

/**
 * Slack-specific notification with webhook URL and channel name.
 *
 * <p>Messages can include Slack markdown formatting (e.g. {@code *bold*}, {@code _italic_}).</p>
 *
 * <pre>{@code
 * SlackNotification slack = SlackNotification.builder()
 *     .recipient("#general")
 *     .webhookUrl("https://hooks.slack.com/services/T00/B00/xxx")
 *     .slackChannel("#general")
 *     .message("*Deploy* completed successfully")
 *     .build();
 * }</pre>
 */
public class SlackNotification extends Notification {

    private final String webhookUrl;
    private final String slackChannel;

    private SlackNotification(Builder builder) {
        super(builder);
        this.webhookUrl = builder.webhookUrl;
        this.slackChannel = builder.slackChannel;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public String getSlackChannel() {
        return slackChannel;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends Notification.Builder<Builder> {
        private String webhookUrl;
        private String slackChannel;

        public Builder webhookUrl(String webhookUrl) {
            this.webhookUrl = webhookUrl;
            return this;
        }

        public Builder slackChannel(String slackChannel) {
            this.slackChannel = slackChannel;
            return this;
        }

        @Override
        public SlackNotification build() {
            return new SlackNotification(this);
        }
    }
}
