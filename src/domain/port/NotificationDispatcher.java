package com.university.notifications.domain.port;

import com.university.notifications.domain.model.UniversityNotification;

/**
 * Primary port defining the contract for every notification delivery channel.
 *
 * <h2>Design rationale – Strategy Pattern</h2>
 * <p>This interface is the heart of the Strategy Pattern applied to notification
 * dispatch. Each concrete implementation (email, SMS, push) encapsulates the
 * sending algorithm for its channel while the application layer works exclusively
 * against this interface.</p>
 *
 * <p>Adding a new channel (e.g., WhatsApp, Telegram) requires only:
 * <ol>
 *   <li>Implementing {@code NotificationDispatcher}.</li>
 *   <li>Registering the implementation in {@code NotificationDispatcherFactory}.</li>
 * </ol>
 * No existing code is modified – the Open/Closed Principle is fully preserved.</p>
 *
 * <h2>Return value</h2>
 * <p>{@code dispatch} returns {@code true} when the channel infrastructure
 * acknowledges the message and {@code false} (or throws) when delivery fails.
 * The application service is responsible for updating the notification status
 * based on this result.</p>
 */
public interface NotificationDispatcher {

    /**
     * Delivers the given notification through this dispatcher's channel.
     *
     * @param notification the notification to send; never {@code null}
     * @return {@code true} if the message was accepted for delivery, {@code false} otherwise
     * @throws NotificationDispatchException if the channel cannot be reached
     */
    boolean dispatch(UniversityNotification notification) throws NotificationDispatchException;

    /**
     * Returns a human-readable label for this channel, used in logs and audit trails.
     *
     * @return channel label (e.g., "EMAIL", "SMS", "PUSH_NOTIFICATION")
     */
    String getChannelLabel();
}
