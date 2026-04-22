package com.university.notifications.infrastructure.channel;

import com.university.notifications.domain.model.UniversityNotification;
import com.university.notifications.domain.port.NotificationDispatcher;
import com.university.notifications.domain.port.NotificationDispatchException;

/**
 * Concrete {@link NotificationDispatcher} for the mobile push notification channel.
 *
 * <p>Push notifications are delivered to a user's registered mobile device via a
 * device token. They consist of a short title (the subject) and a brief body,
 * because mobile OS notification drawers truncate long text.</p>
 *
 * <h2>What a real implementation would add</h2>
 * <ul>
 *   <li>Integration with Firebase Cloud Messaging (FCM) or Apple Push Notification
 *       Service (APNs) via their respective SDKs or REST APIs</li>
 *   <li>Platform-specific payload construction (FCM Data vs Notification payload)</li>
 *   <li>Badge count management and notification grouping</li>
 *   <li>Silent / background notifications for data sync events</li>
 *   <li>Device token refresh handling on token expiry</li>
 * </ul>
 */
public final class PushNotificationDispatcher implements NotificationDispatcher {

    private static final String CHANNEL_LABEL  = "PUSH_NOTIFICATION";
    private static final int    MAX_BODY_CHARS = 200;

    // Simulated app identifier registered with the push gateway
    private final String applicationId;

    public PushNotificationDispatcher(String applicationId) {
        this.applicationId = applicationId;
    }

    // -------------------------------------------------------------------------
    // NotificationDispatcher implementation
    // -------------------------------------------------------------------------

    @Override
    public boolean dispatch(UniversityNotification notification)
            throws NotificationDispatchException {

        validateDeviceToken(notification);

        String deviceToken = notification.getRecipient().getDeviceToken();
        String title       = notification.resolveSubject();
        String body        = truncate(notification.getMessageContent(), MAX_BODY_CHARS);

        // ── Simulated push payload transmission ──────────────────────────────
        System.out.println("┌─ [PUSH DISPATCHER] ─────────────────────────────────────────");
        System.out.printf ("│  App ID      : %s%n", applicationId);
        System.out.printf ("│  Device Token: %s%n", maskToken(deviceToken));
        System.out.printf ("│  Recipient   : %s%n", notification.getRecipient().getFullName());
        System.out.printf ("│  Code        : %s%n", notification.getNotificationCode());
        System.out.printf ("│  Title       : %s%n", title);
        System.out.printf ("│  Body        : %s%n", body);
        System.out.println("└──────────────────────────────────────────────────────────────");
        // ── End simulated transmission ────────────────────────────────────────

        return true;
    }

    @Override
    public String getChannelLabel() {
        return CHANNEL_LABEL;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void validateDeviceToken(UniversityNotification notification) {
        String token = notification.getRecipient().getDeviceToken();
        if (token == null || token.isBlank()) {
            throw new NotificationDispatchException(
                CHANNEL_LABEL,
                notification.getNotificationCode(),
                String.format("Recipient '%s' has no registered device token for push notifications.",
                    notification.getRecipient().getFullName())
            );
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null)              return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /** Masks all but the last 8 characters of the device token for safe logging. */
    private String maskToken(String token) {
        if (token.length() <= 8) return "****";
        return "*".repeat(token.length() - 8) + token.substring(token.length() - 8);
    }
}
