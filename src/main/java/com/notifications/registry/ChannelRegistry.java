/*
 * Copyright (c) 2026 Edgar Miguel Mamani Condori. All rights reserved.
 *
 * This software is proprietary and confidential. Unauthorized copying,
 * modification, distribution, or use of this software, in whole or in part,
 * is strictly prohibited without prior written authorization from the author.
 *
 * Contact: miguel.coder.pe@gmail.com
 */

package com.notifications.registry;

import com.notifications.core.NotificationSender;
import com.notifications.exception.ValidationException;

import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry that maps channel names to their {@link NotificationSender} implementations.
 *
 * <p>Not a singleton — create and inject instances as needed. Thread-safe for
 * concurrent registration and lookup.</p>
 *
 * <pre>{@code
 * ChannelRegistry registry = new ChannelRegistry();
 * registry.register(new EmailSender(emailProvider));
 * registry.register(new SmsSender(smsProvider));
 *
 * Optional<NotificationSender> sender = registry.getSender("email");
 * }</pre>
 */
public class ChannelRegistry {

    private final Map<String, NotificationSender> senders = new ConcurrentHashMap<>();

    /**
     * Registers a sender for its channel. Replaces any previously registered
     * sender for the same channel.
     *
     * @param sender the sender to register
     * @throws ValidationException if the sender or its channel is null/blank
     */
    public void register(NotificationSender sender) {
        if (sender == null) {
            throw new ValidationException("Sender must not be null");
        }
        if (sender.getChannel() == null || sender.getChannel().isBlank()) {
            throw new ValidationException("Sender channel must not be null or blank");
        }
        senders.put(sender.getChannel(), sender);
    }

    /** Returns the sender for the given channel, or empty if not registered. */
    public Optional<NotificationSender> getSender(String channel) {
        return Optional.ofNullable(senders.get(channel));
    }

    /** Returns a snapshot copy of all registered senders. */
    public Map<String, NotificationSender> getAllSenders() {
        return Map.copyOf(senders);
    }

    /** Returns true if a sender is registered for the given channel. */
    public boolean hasChannel(String channel) {
        return senders.containsKey(channel);
    }

    /**
     * Discovers and registers {@link NotificationSender} implementations via
     * {@link ServiceLoader}.
     *
     * <p>Third-party modules can provide senders by listing their implementation
     * in {@code META-INF/services/com.notifications.core.NotificationSender}
     * (classpath) or via {@code provides} directives in their {@code module-info.java}
     * (JPMS). Discovered senders are registered into this registry.</p>
     *
     * <p>Built-in senders that require provider injection are not auto-discovered;
     * they should be registered manually via {@link #register(NotificationSender)}.</p>
     */
    public void discoverSenders() {
        ServiceLoader<NotificationSender> loader = ServiceLoader.load(NotificationSender.class);
        for (NotificationSender sender : loader) {
            register(sender);
        }
    }
}
