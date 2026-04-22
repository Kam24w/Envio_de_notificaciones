package com.university.notifications.application.service;

import com.university.notifications.domain.enums.NotificationStatus;

import java.time.LocalDateTime;

/**
 * Immutable value object returned by the notification service after each
 * dispatch attempt. Provides the caller with a structured summary of the
 * outcome without exposing internal domain objects.
 */
public final class NotificationDeliveryResult {

    private final String             notificationCode;
    private final String             recipientName;
    private final String             channelLabel;
    private final NotificationStatus finalStatus;
    private final LocalDateTime      processedAt;
    private final String             failureReason;   // null on success

    // -------------------------------------------------------------------------
    // Static factory methods (self-documenting construction)
    // -------------------------------------------------------------------------

    public static NotificationDeliveryResult success(
            String notificationCode,
            String recipientName,
            String channelLabel) {

        return new NotificationDeliveryResult(
            notificationCode, recipientName, channelLabel,
            NotificationStatus.SENT, LocalDateTime.now(), null
        );
    }

    public static NotificationDeliveryResult failure(
            String notificationCode,
            String recipientName,
            String channelLabel,
            String reason) {

        return new NotificationDeliveryResult(
            notificationCode, recipientName, channelLabel,
            NotificationStatus.FAILED, LocalDateTime.now(), reason
        );
    }

    // -------------------------------------------------------------------------
    // Private constructor
    // -------------------------------------------------------------------------

    private NotificationDeliveryResult(
            String             notificationCode,
            String             recipientName,
            String             channelLabel,
            NotificationStatus finalStatus,
            LocalDateTime      processedAt,
            String             failureReason) {

        this.notificationCode = notificationCode;
        this.recipientName    = recipientName;
        this.channelLabel     = channelLabel;
        this.finalStatus      = finalStatus;
        this.processedAt      = processedAt;
        this.failureReason    = failureReason;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String             getNotificationCode() { return notificationCode; }
    public String             getRecipientName()    { return recipientName;    }
    public String             getChannelLabel()     { return channelLabel;     }
    public NotificationStatus getFinalStatus()      { return finalStatus;      }
    public LocalDateTime      getProcessedAt()      { return processedAt;      }
    public boolean            isSuccessful()        { return finalStatus == NotificationStatus.SENT; }
    public String             getFailureReason()    { return failureReason;    }

    @Override
    public String toString() {
        if (isSuccessful()) {
            return String.format("✔ SENT   [%s] → %s via %s at %s",
                notificationCode, recipientName, channelLabel, processedAt);
        }
        return String.format("✘ FAILED [%s] → %s via %s | Reason: %s",
            notificationCode, recipientName, channelLabel, failureReason);
    }
}
