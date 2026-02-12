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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChannelRegistryTest {

    @Mock
    private NotificationSender emailSender;

    @Mock
    private NotificationSender smsSender;

    private ChannelRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry();
    }

    @Test
    void register_validSender_canBeRetrieved() {
        when(emailSender.getChannel()).thenReturn("email");
        registry.register(emailSender);

        Optional<NotificationSender> result = registry.getSender("email");

        assertTrue(result.isPresent());
        assertEquals(emailSender, result.get());
    }

    @Test
    void register_multipleSenders_allRetrievable() {
        when(emailSender.getChannel()).thenReturn("email");
        when(smsSender.getChannel()).thenReturn("sms");
        registry.register(emailSender);
        registry.register(smsSender);

        assertTrue(registry.getSender("email").isPresent());
        assertTrue(registry.getSender("sms").isPresent());
        assertEquals(2, registry.getAllSenders().size());
    }

    @Test
    void register_nullSender_throwsValidationException() {
        assertThrows(ValidationException.class, () -> registry.register(null));
    }

    @Test
    void register_senderWithNullChannel_throwsValidationException() {
        when(emailSender.getChannel()).thenReturn(null);
        assertThrows(ValidationException.class, () -> registry.register(emailSender));
    }

    @Test
    void register_senderWithBlankChannel_throwsValidationException() {
        when(emailSender.getChannel()).thenReturn("  ");
        assertThrows(ValidationException.class, () -> registry.register(emailSender));
    }

    @Test
    void getSender_unregisteredChannel_returnsEmpty() {
        Optional<NotificationSender> result = registry.getSender("unknown");
        assertTrue(result.isEmpty());
    }

    @Test
    void hasChannel_registeredChannel_returnsTrue() {
        when(emailSender.getChannel()).thenReturn("email");
        registry.register(emailSender);

        assertTrue(registry.hasChannel("email"));
    }

    @Test
    void hasChannel_unregisteredChannel_returnsFalse() {
        assertFalse(registry.hasChannel("email"));
    }

    @Test
    void register_duplicateChannel_replacesExisting() {
        when(emailSender.getChannel()).thenReturn("email");
        when(smsSender.getChannel()).thenReturn("email");
        registry.register(emailSender);
        registry.register(smsSender);

        Optional<NotificationSender> result = registry.getSender("email");
        assertTrue(result.isPresent());
        assertEquals(smsSender, result.get());
        assertEquals(1, registry.getAllSenders().size());
    }

    @Test
    void getAllSenders_returnsUnmodifiableMap() {
        when(emailSender.getChannel()).thenReturn("email");
        registry.register(emailSender);

        assertThrows(UnsupportedOperationException.class, () ->
                registry.getAllSenders().put("sms", smsSender));
    }

    @Test
    void discoverSenders_withNoProviders_registersNothing() {
        registry.discoverSenders();

        assertTrue(registry.getAllSenders().isEmpty());
    }

    @Test
    void concurrentRegister_multipleThreads_allSendersRegistered() throws InterruptedException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final String channel = "channel-" + i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    NotificationSender sender = mock(NotificationSender.class);
                    when(sender.getChannel()).thenReturn(channel);
                    registry.register(sender);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(threadCount, registry.getAllSenders().size());
        for (int i = 0; i < threadCount; i++) {
            assertTrue(registry.hasChannel("channel-" + i));
        }
    }

    @Test
    void concurrentReadWhileRegistering_doesNotThrow() throws InterruptedException {
        int writerCount = 10;
        int readerCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(writerCount + readerCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerCount + readerCount);
        List<Exception> errors = new ArrayList<>();

        for (int i = 0; i < writerCount; i++) {
            final String channel = "ch-" + i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    NotificationSender sender = mock(NotificationSender.class);
                    when(sender.getChannel()).thenReturn(channel);
                    registry.register(sender);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    synchronized (errors) { errors.add(e); }
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        for (int i = 0; i < readerCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < 50; j++) {
                        registry.getSender("ch-0");
                        registry.getAllSenders();
                        registry.hasChannel("ch-0");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    synchronized (errors) { errors.add(e); }
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        assertTrue(errors.isEmpty(), "Concurrent access produced errors: " + errors);
    }
}
