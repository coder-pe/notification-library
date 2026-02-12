/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

/**
 * Notification library module — framework-agnostic, zero-dependency
 * notification sending through pluggable channels.
 */
module com.notifications {
    exports com.notifications.core;
    exports com.notifications.registry;
    exports com.notifications.exception;
    exports com.notifications.channel.email;
    exports com.notifications.channel.sms;
    exports com.notifications.channel.push;
    exports com.notifications.channel.slack;

    uses com.notifications.core.NotificationSender;
}
