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

import com.notifications.core.AbstractNotificationSender;
import com.notifications.exception.ValidationException;

/**
 * Sender implementation for the SMS channel.
 *
 * <p>Validates phone numbers in E.164 format ({@code +[country][number]}),
 * enforces the 160-character message limit per SMS standard, and delegates
 * sending to an {@link SmsProvider}.</p>
 */
public class SmsSender extends AbstractNotificationSender<SmsNotification> {

    private static final String E164_REGEX = "^\\+[1-9]\\d{1,14}$";

    private final SmsProvider provider;

    public SmsSender(SmsProvider provider) {
        super(SmsNotification.class);
        this.provider = provider;
    }

    @Override
    public String getChannel() {
        return "sms";
    }

    @Override
    protected void validate(SmsNotification sms) {
        requireNonBlank(sms.getPhoneNumber(), "Phone number");
        if (!sms.getPhoneNumber().matches(E164_REGEX)) {
            throw new ValidationException(
                    "Invalid phone number format (E.164 required): " + sms.getPhoneNumber());
        }
        requireNonBlank(sms.getMessage(), "SMS message");
        if (sms.getMessage().length() > SmsNotification.MAX_MESSAGE_LENGTH) {
            throw new ValidationException(
                    "SMS message exceeds " + SmsNotification.MAX_MESSAGE_LENGTH + " characters");
        }
    }

    @Override
    protected void doSend(SmsNotification sms) {
        provider.sendSms(sms.getPhoneNumber(), sms.getMessage());
    }
}
