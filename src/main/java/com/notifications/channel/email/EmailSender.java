/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.channel.email;

import com.notifications.core.AbstractNotificationSender;
import com.notifications.exception.ValidationException;

/**
 * Sender implementation for the email channel.
 *
 * <p>Validates email addresses (recipient and from), requires subject and message,
 * and delegates sending to an {@link EmailProvider}.</p>
 */
public class EmailSender extends AbstractNotificationSender<EmailNotification> {

    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final EmailProvider provider;

    public EmailSender(EmailProvider provider) {
        super(EmailNotification.class);
        this.provider = provider;
    }

    @Override
    public String getChannel() {
        return "email";
    }

    @Override
    protected void validate(EmailNotification email) {
        requireNonBlank(email.getRecipient(), "Email recipient");
        requireValidEmail(email.getRecipient(), "Email recipient");
        requireNonBlank(email.getFrom(), "Email sender (from)");
        requireValidEmail(email.getFrom(), "Email sender (from)");
        requireNonBlank(email.getSubject(), "Email subject");
        requireNonBlank(email.getMessage(), "Email message");
    }

    @Override
    protected void doSend(EmailNotification email) {
        provider.sendEmail(email.getFrom(), email.getRecipient(),
                email.getSubject(), email.getMessage(), email.getContentType());
    }

    private void requireValidEmail(String value, String fieldName) {
        if (!value.matches(EMAIL_REGEX)) {
            throw new ValidationException("Invalid " + fieldName.toLowerCase() + ": " + value);
        }
    }
}
