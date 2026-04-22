package com.university.notifications.infrastructure.repository;

import com.university.notifications.domain.enums.NotificationStatus;
import com.university.notifications.domain.enums.NotificationType;
import com.university.notifications.domain.model.UniversityNotification;
import com.university.notifications.domain.port.NotificationRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe, in-memory implementation of {@link NotificationRepository}.
 *
 * <p>Suitable for development, testing, and demonstration purposes.
 * In production this would be replaced by a JPA, JDBC, or NoSQL implementation
 * injected at the infrastructure boundary – the domain and application layers
 * remain entirely unaffected by such a swap.</p>
 */
public final class InMemoryNotificationRepository implements NotificationRepository {

    /** Keyed by {@code notificationCode} for O(1) lookups. */
    private final Map<String, UniversityNotification> store = new ConcurrentHashMap<>();

    // -------------------------------------------------------------------------
    // NotificationRepository implementation
    // -------------------------------------------------------------------------

    @Override
    public void save(UniversityNotification notification) {
        Objects.requireNonNull(notification, "notification must not be null");
        store.put(notification.getNotificationCode(), notification);
    }

    @Override
    public Optional<UniversityNotification> findByCode(String notificationCode) {
        return Optional.ofNullable(store.get(notificationCode));
    }

    @Override
    public List<UniversityNotification> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(UniversityNotification::getScheduledAt).reversed())
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<UniversityNotification> findByRecipientId(String recipientId) {
        return store.values().stream()
                .filter(n -> n.getRecipient().getRecipientId().equals(recipientId))
                .sorted(Comparator.comparing(UniversityNotification::getScheduledAt).reversed())
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<UniversityNotification> findByStatus(NotificationStatus status) {
        return store.values().stream()
                .filter(n -> n.getStatus() == status)
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<UniversityNotification> findByType(NotificationType type) {
        return store.values().stream()
                .filter(n -> n.getNotificationType() == type)
                .collect(Collectors.toUnmodifiableList());
    }

    /** Returns the total number of notifications stored (useful for tests). */
    public int count() {
        return store.size();
    }
}
