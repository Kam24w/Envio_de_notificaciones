package com.university.notifications.infrastructure.factory;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.port.NotificationDispatcher;
import com.university.notifications.infrastructure.channel.EmailNotificationDispatcher;
import com.university.notifications.infrastructure.channel.PushNotificationDispatcher;
import com.university.notifications.infrastructure.channel.SmsNotificationDispatcher;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Factory responsible for providing the correct {@link NotificationDispatcher}
 * implementation for a given {@link NotificationChannel}.
 *
 * <h2>Design rationale</h2>
 * <p>Centralising channel-to-dispatcher mapping here means that neither the
 * application service nor any domain class needs to know which concrete
 * implementation handles a given channel. This factory is the only component
 * that must be touched when a new channel is introduced – all other classes
 * remain unchanged (Open/Closed Principle).</p>
 *
 * <p>In a Spring or CDI environment this class would be replaced by dependency
 * injection; the factory pattern is used here to remain framework-agnostic.</p>
 */
public final class NotificationDispatcherFactory {

    private final Map<NotificationChannel, NotificationDispatcher> dispatcherRegistry;

    /**
     * Constructs the factory and registers all available channel dispatchers.
     *
     * <p>To add a new channel:
     * <ol>
     *   <li>Create a class implementing {@link NotificationDispatcher}.</li>
     *   <li>Add its corresponding {@link NotificationChannel} enum constant.</li>
     *   <li>Register it in this constructor.</li>
     * </ol>
     * No other file in the system needs to change.</p>
     */
    public NotificationDispatcherFactory() {
        Map<NotificationChannel, NotificationDispatcher> registry =
                new EnumMap<>(NotificationChannel.class);

        registry.put(NotificationChannel.EMAIL,
                new EmailNotificationDispatcher(
                    "notifications@university.edu",
                    "University Notification System"
                ));

        registry.put(NotificationChannel.SMS,
                new SmsNotificationDispatcher());

        registry.put(NotificationChannel.PUSH_NOTIFICATION,
                new PushNotificationDispatcher("com.university.mobileapp"));

        this.dispatcherRegistry = Collections.unmodifiableMap(registry);
    }

    /**
     * Returns the dispatcher registered for the given channel.
     *
     * @param channel the delivery channel to look up
     * @return the associated {@link NotificationDispatcher}
     * @throws IllegalArgumentException if no dispatcher is registered for the channel
     */
    public NotificationDispatcher getDispatcher(NotificationChannel channel) {
        NotificationDispatcher dispatcher = dispatcherRegistry.get(channel);

        if (dispatcher == null) {
            throw new IllegalArgumentException(
                String.format("No dispatcher registered for channel '%s'. " +
                    "Implement NotificationDispatcher and register it in NotificationDispatcherFactory.",
                    channel)
            );
        }

        return dispatcher;
    }

    /**
     * Returns {@code true} if a dispatcher is registered for the given channel.
     *
     * @param channel the channel to check
     * @return {@code true} if the channel is supported
     */
    public boolean isChannelSupported(NotificationChannel channel) {
        return dispatcherRegistry.containsKey(channel);
    }
}
