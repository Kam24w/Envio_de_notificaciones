package com.university.notifications.domain.port;

/**
 * Unchecked exception thrown when a {@link NotificationDispatcher} fails to
 * deliver a notification due to a channel-level error (e.g., SMTP timeout,
 * SMS gateway refusal, push service unavailability).
 *
 * <p>Wrapping a checked exception in this runtime exception keeps the
 * {@code NotificationDispatcher} interface clean while still providing
 * full causal chain information for logging and monitoring.</p>
 */
public class NotificationDispatchException extends RuntimeException {

    private final String channelLabel;
    private final String notificationCode;

    public NotificationDispatchException(
            String channelLabel,
            String notificationCode,
            String message) {

        super(message);
        this.channelLabel       = channelLabel;
        this.notificationCode   = notificationCode;
    }

    public NotificationDispatchException(
            String    channelLabel,
            String    notificationCode,
            String    message,
            Throwable cause) {

        super(message, cause);
        this.channelLabel       = channelLabel;
        this.notificationCode   = notificationCode;
    }

    public String getChannelLabel()     { return channelLabel;     }
    public String getNotificationCode() { return notificationCode; }

    @Override
    public String toString() {
        return String.format(
            "NotificationDispatchException{channel='%s', code='%s', message='%s'}",
            channelLabel, notificationCode, getMessage()
        );
    }
}
