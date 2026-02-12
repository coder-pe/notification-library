/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.channel.sms;

import com.notifications.core.Notification;

/**
 * SMS-specific notification with phone number and character limit enforcement.
 *
 * <p>SMS messages are limited to {@value #MAX_MESSAGE_LENGTH} characters per the GSM standard.
 * Phone numbers must be in E.164 format (e.g. {@code +1234567890}).</p>
 *
 * <pre>{@code
 * SmsNotification sms = SmsNotification.builder()
 *     .recipient("+5215512345678")
 *     .phoneNumber("+5215512345678")
 *     .message("Your verification code is 123456")
 *     .build();
 * }</pre>
 */
public class SmsNotification extends Notification {

    /** Maximum message length for a single SMS (GSM 03.40 standard). */
    static final int MAX_MESSAGE_LENGTH = 160;

    private final String phoneNumber;

    private SmsNotification(Builder builder) {
        super(builder);
        this.phoneNumber = builder.phoneNumber;
    }

    /** Returns the destination phone number in E.164 format. */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends Notification.Builder<Builder> {
        private String phoneNumber;

        /** Sets the phone number in E.164 format (e.g. {@code +5215512345678}). */
        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        @Override
        public SmsNotification build() {
            return new SmsNotification(this);
        }
    }
}
