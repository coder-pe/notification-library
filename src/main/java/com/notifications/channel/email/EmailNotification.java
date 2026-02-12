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

import com.notifications.core.Notification;

import java.util.List;

/**
 * Email-specific notification with subject, sender address, CC/BCC and content type.
 *
 * <pre>{@code
 * EmailNotification email = EmailNotification.builder()
 *     .recipient("user@example.com")
 *     .from("noreply@company.com")
 *     .subject("Welcome!")
 *     .message("<h1>Hello</h1>")
 *     .contentType("text/html")
 *     .cc(List.of("manager@company.com"))
 *     .build();
 * }</pre>
 */
public class EmailNotification extends Notification {

    private final String subject;
    private final String from;
    private final List<String> cc;
    private final List<String> bcc;
    private final String contentType;

    private EmailNotification(Builder builder) {
        super(builder);
        this.subject = builder.subject;
        this.from = builder.from;
        this.cc = builder.cc != null ? List.copyOf(builder.cc) : List.of();
        this.bcc = builder.bcc != null ? List.copyOf(builder.bcc) : List.of();
        this.contentType = builder.contentType != null ? builder.contentType : "text/plain";
    }

    public String getSubject() {
        return subject;
    }

    public String getFrom() {
        return from;
    }

    /** Returns CC recipients, or an empty list if none. */
    public List<String> getCc() {
        return cc;
    }

    /** Returns BCC recipients, or an empty list if none. */
    public List<String> getBcc() {
        return bcc;
    }

    /** Returns the content type, defaults to {@code "text/plain"}. */
    public String getContentType() {
        return contentType;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends Notification.Builder<Builder> {
        private String subject;
        private String from;
        private List<String> cc;
        private List<String> bcc;
        private String contentType;

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        public Builder cc(List<String> cc) {
            this.cc = cc;
            return this;
        }

        public Builder bcc(List<String> bcc) {
            this.bcc = bcc;
            return this;
        }

        /** Sets content type. Defaults to {@code "text/plain"} if not set. */
        public Builder contentType(String contentType) {
            this.contentType = contentType;
            return this;
        }

        @Override
        public EmailNotification build() {
            return new EmailNotification(this);
        }
    }
}
