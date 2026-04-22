package com.university.notifications.application.service;

import com.university.notifications.domain.enums.NotificationStatus;
import com.university.notifications.domain.enums.NotificationType;
import com.university.notifications.domain.model.UniversityNotification;
import com.university.notifications.domain.port.NotificationDispatchException;
import com.university.notifications.domain.port.NotificationDispatcher;
import com.university.notifications.domain.port.NotificationRepository;
import com.university.notifications.infrastructure.factory.NotificationDispatcherFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Central application service that coordinates the full notification lifecycle:
 * persist → dispatch → update status → return result.
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Resolve the correct {@link NotificationDispatcher} via the factory.</li>
 *   <li>Persist the notification before and after dispatch (audit trail).</li>
 *   <li>Mutate the notification's status based on dispatch outcome.</li>
 *   <li>Return a structured {@link NotificationDeliveryResult} to the caller.</li>
 * </ul>
 *
 * <p>This class contains <strong>zero</strong> channel-specific or
 * notification-type-specific logic. It works entirely through abstractions,
 * which makes it stable even as the system grows.</p>
 */
public final class NotificationOrchestrationService {

    private final NotificationDispatcherFactory dispatcherFactory;
    private final NotificationRepository        notificationRepository;

    /**
     * @param dispatcherFactory    factory that resolves channel dispatchers
     * @param notificationRepository persistence port for audit and retrieval
     */
    public NotificationOrchestrationService(
            NotificationDispatcherFactory dispatcherFactory,
            NotificationRepository        notificationRepository) {

        Objects.requireNonNull(dispatcherFactory,     "dispatcherFactory must not be null");
        Objects.requireNonNull(notificationRepository, "notificationRepository must not be null");

        this.dispatcherFactory     = dispatcherFactory;
        this.notificationRepository = notificationRepository;
    }

    // -------------------------------------------------------------------------
    // Core dispatch operation
    // -------------------------------------------------------------------------

    /**
     * Sends a single notification through its designated delivery channel.
     *
     * <p>The notification is persisted with {@code PENDING} status before
     * dispatch, and updated to {@code SENT} or {@code FAILED} afterwards.
     * This ensures a complete audit trail regardless of dispatch outcome.</p>
     *
     * @param notification the notification to dispatch; must not be {@code null}
     * @return a structured delivery result reflecting the final outcome
     */
    public NotificationDeliveryResult send(UniversityNotification notification) {
        Objects.requireNonNull(notification, "notification must not be null");

        // 1. Persist in PENDING state for audit trail
        notificationRepository.save(notification);

        // 2. Resolve the dispatcher for the designated channel
        NotificationDispatcher dispatcher =
                dispatcherFactory.getDispatcher(notification.getDeliveryChannel());

        // 3. Attempt dispatch and update status
        try {
            boolean accepted = dispatcher.dispatch(notification);

            if (accepted) {
                notification.markAsSent();
                notificationRepository.save(notification);

                return NotificationDeliveryResult.success(
                        notification.getNotificationCode(),
                        notification.getRecipient().getFullName(),
                        dispatcher.getChannelLabel()
                );
            }

            // Dispatcher returned false – delivery was rejected without an exception
            notification.markAsFailed();
            notificationRepository.save(notification);

            return NotificationDeliveryResult.failure(
                    notification.getNotificationCode(),
                    notification.getRecipient().getFullName(),
                    dispatcher.getChannelLabel(),
                    "Channel dispatcher rejected the message without a specific error."
            );

        } catch (NotificationDispatchException dispatchEx) {
            notification.markAsFailed();
            notificationRepository.save(notification);

            System.err.printf("[DISPATCH ERROR] %s%n", dispatchEx);

            return NotificationDeliveryResult.failure(
                    notification.getNotificationCode(),
                    notification.getRecipient().getFullName(),
                    dispatcher.getChannelLabel(),
                    dispatchEx.getMessage()
            );

        } catch (Exception unexpectedEx) {
            notification.markAsFailed();
            notificationRepository.save(notification);

            System.err.printf("[UNEXPECTED ERROR] Code=%s | %s%n",
                    notification.getNotificationCode(), unexpectedEx.getMessage());

            return NotificationDeliveryResult.failure(
                    notification.getNotificationCode(),
                    notification.getRecipient().getFullName(),
                    dispatcher.getChannelLabel(),
                    "Unexpected error: " + unexpectedEx.getMessage()
            );
        }
    }

    // -------------------------------------------------------------------------
    // Batch dispatch
    // -------------------------------------------------------------------------

    /**
     * Dispatches a list of notifications, collecting results for each one.
     * Processing continues even if individual dispatches fail, so a single
     * bad notification does not block the rest of the batch.
     *
     * @param notifications the list to process; must not be {@code null}
     * @return a result entry per notification, in the same order as the input list
     */
    public List<NotificationDeliveryResult> sendBatch(
            List<UniversityNotification> notifications) {

        Objects.requireNonNull(notifications, "notifications list must not be null");

        List<NotificationDeliveryResult> results = new ArrayList<>(notifications.size());

        for (UniversityNotification notification : notifications) {
            results.add(send(notification));
        }

        return results;
    }

    // -------------------------------------------------------------------------
    // Query operations (delegated to repository)
    // -------------------------------------------------------------------------

    /**
     * Returns all notifications sent to a specific recipient, newest first.
     *
     * @param recipientId the target recipient's unique identifier
     * @return unmodifiable list of that recipient's notifications
     */
    public List<UniversityNotification> getNotificationsForRecipient(String recipientId) {
        return notificationRepository.findByRecipientId(recipientId);
    }

    /**
     * Returns all notifications currently in {@code PENDING} status.
     * Useful for a retry job that re-attempts undelivered notifications.
     *
     * @return list of pending notifications
     */
    public List<UniversityNotification> getPendingNotifications() {
        return notificationRepository.findByStatus(NotificationStatus.PENDING);
    }

    /**
     * Returns all notifications of a specific academic type.
     *
     * @param type the category to filter by
     * @return list of matching notifications
     */
    public List<UniversityNotification> getNotificationsByType(NotificationType type) {
        return notificationRepository.findByType(type);
    }

    /**
     * Returns every notification stored in the system, newest first.
     *
     * @return full notification history
     */
    public List<UniversityNotification> getAllNotifications() {
        return notificationRepository.findAll();
    }
}
