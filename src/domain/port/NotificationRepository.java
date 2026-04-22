package com.university.notifications.domain.port;

import com.university.notifications.domain.enums.NotificationStatus;
import com.university.notifications.domain.enums.NotificationType;
import com.university.notifications.domain.model.UniversityNotification;

import java.util.List;
import java.util.Optional;

/**
 * Secondary port for notification persistence.
 *
 * <p>By defining persistence as an interface in the domain layer, the core business
 * logic never depends on a specific database or ORM. Implementations (in-memory,
 * JPA, MongoDB, etc.) live in the infrastructure layer and are injected at runtime.</p>
 */
public interface NotificationRepository {

    /**
     * Persists a new notification or updates an existing one.
     *
     * @param notification the notification to save
     */
    void save(UniversityNotification notification);

    /**
     * Retrieves a notification by its unique code.
     *
     * @param notificationCode the UUID-based code assigned at creation
     * @return an {@link Optional} containing the notification if found
     */
    Optional<UniversityNotification> findByCode(String notificationCode);

    /**
     * Returns all notifications in the repository ordered by scheduled date descending.
     *
     * @return unmodifiable list of notifications
     */
    List<UniversityNotification> findAll();

    /**
     * Returns all notifications for a specific recipient.
     *
     * @param recipientId the recipient's unique identifier
     * @return list of notifications belonging to this recipient
     */
    List<UniversityNotification> findByRecipientId(String recipientId);

    /**
     * Returns all notifications currently in a given status.
     *
     * @param status the target lifecycle status
     * @return list of matching notifications
     */
    List<UniversityNotification> findByStatus(NotificationStatus status);

    /**
     * Returns all notifications of a specific type.
     *
     * @param type the notification category to filter by
     * @return list of matching notifications
     */
    List<UniversityNotification> findByType(NotificationType type);
}
