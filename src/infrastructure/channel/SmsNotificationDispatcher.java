package com.university.notifications.infrastructure.channel;

import com.university.notifications.domain.model.UniversityNotification;
import com.university.notifications.domain.port.NotificationDispatcher;
import com.university.notifications.domain.port.NotificationDispatchException;

/**
 * Concrete {@link NotificationDispatcher} for the SMS channel.
 *
 * <p>SMS messages have strict length constraints (160 characters per segment)
 * and must be kept concise. This dispatcher truncates or abbreviates the message
 * body to respect carrier limits while preserving the key information.</p>
 *
 * <h2>What a real implementation would add</h2>
 * <ul>
 *   <li>Integration with an SMS gateway SDK (Twilio, Nexmo/Vonage, AWS SNS)</li>
 *   <li>International phone number normalisation (E.164 format)</li>
 *   <li>Opt-out / DND list checking before transmission</li>
 *   <li>Character-set handling for Unicode vs GSM-7 encoding</li>
 *   <li>Delivery receipt callbacks and retry on transient failures</li>
 * </ul>
 */
public final class SmsNotificationDispatcher implements NotificationDispatcher {

    private static final String CHANNEL_LABEL       = "SMS";
    private static final int    MAX_SMS_LENGTH       = 160;
    private static final String UNIVERSITY_SHORT_CODE = "UNI-ALERT";

    @Override
    public boolean dispatch(UniversityNotification notification)
            throws NotificationDispatchException {

        validatePhoneNumber(notification);

        String phoneNumber  = notification.getRecipient().getPhoneNumber();
        String smsBody      = buildSmsBody(notification);

        // ── Simulated gateway transmission ───────────────────────────────────
        System.out.println("┌─ [SMS DISPATCHER] ──────────────────────────────────────────");
        System.out.printf ("│  From     : %s%n", UNIVERSITY_SHORT_CODE);
        System.out.printf ("│  To       : %s (%s)%n",
                notification.getRecipient().getFullName(), phoneNumber);
        System.out.printf ("│  Code     : %s%n", notification.getNotificationCode());
        System.out.printf ("│  Chars    : %d / %d%n", smsBody.length(), MAX_SMS_LENGTH);
        System.out.printf ("│  Message  : %s%n", smsBody);
        System.out.println("└──────────────────────────────────────────────────────────────");
        // ── End simulated transmission ───────────────────────────────────────

        return true;
    }

    @Override
    public String getChannelLabel() {
        return CHANNEL_LABEL;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void validatePhoneNumber(UniversityNotification notification) {
        String phone = notification.getRecipient().getPhoneNumber();
        if (phone == null || phone.isBlank()) {
            throw new NotificationDispatchException(
                CHANNEL_LABEL,
                notification.getNotificationCode(),
                String.format("Recipient '%s' has no phone number registered.",
                    notification.getRecipient().getFullName())
            );
        }
    }

    /**
     * Constructs an SMS-safe body. The subject is prepended so that even if
     * the body is truncated, the recipient knows the purpose of the message.
     */
    private String buildSmsBody(UniversityNotification notification) {
        String prefix  = "[" + notification.getNotificationType().name().replace("_", " ") + "] ";
        String content = notification.getMessageContent();
        String full    = prefix + content;

        if (full.length() <= MAX_SMS_LENGTH) {
            return full;
        }

        // Truncate to fit a single SMS segment and add ellipsis
        return full.substring(0, MAX_SMS_LENGTH - 3) + "...";
    }
}
