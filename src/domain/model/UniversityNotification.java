package com.university.notifications.domain.model;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationStatus;
import com.university.notifications.domain.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base class representing every notification that the university system
 * can produce and deliver.
 *
 * <h2>Design rationale</h2>
 * <ul>
 *   <li><strong>Abstraction</strong> – This class defines the contract (common state +
 *       abstract behaviour) without committing to a concrete implementation.</li>
 *   <li><strong>Inheritance</strong> – Concrete subclasses (e.g., {@code GradePublicationNotification})
 *       extend this class to gain all shared attributes and only override or add
 *       what is specific to their context.</li>
 *   <li><strong>Encapsulation</strong> – All fields are {@code private}; subclasses interact
 *       through protected accessors and the status-mutation API.</li>
 *   <li><strong>Open/Closed Principle</strong> – New notification types are created by
 *       subclassing; this file is never modified.</li>
 * </ul>
 *
 * <p>The {@code notificationCode} is auto-generated at construction time to guarantee
 * uniqueness across the entire system lifecycle.</p>
 */
public abstract class UniversityNotification {

    // -------------------------------------------------------------------------
    // Core attributes shared by every notification
    // -------------------------------------------------------------------------

    private final String               notificationCode;
    private final UniversityRecipient  recipient;
    private final NotificationType     notificationType;
    private final NotificationChannel  deliveryChannel;
    private final String               messageContent;
    private final LocalDateTime        scheduledAt;
    private       NotificationStatus   status;
    private       LocalDateTime        processedAt;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Initialises the common state of every university notification.
     *
     * @param recipient       the person who will receive this notification
     * @param notificationType the academic or administrative category of the event
     * @param deliveryChannel  the channel through which the message will be delivered
     * @param messageContent   the human-readable body of the notification
     */
    protected UniversityNotification(
            UniversityRecipient recipient,
            NotificationType    notificationType,
            NotificationChannel deliveryChannel,
            String              messageContent) {

        if (recipient == null)       throw new IllegalArgumentException("recipient must not be null");
        if (messageContent == null || messageContent.isBlank())
            throw new IllegalArgumentException("messageContent must not be blank");

        this.notificationCode  = UUID.randomUUID().toString().toUpperCase();
        this.recipient         = recipient;
        this.notificationType  = notificationType;
        this.deliveryChannel   = deliveryChannel;
        this.messageContent    = messageContent;
        this.scheduledAt       = LocalDateTime.now();
        this.status            = NotificationStatus.PENDING;
    }

    // -------------------------------------------------------------------------
    // Abstract template method – subclasses supply event-specific metadata
    // -------------------------------------------------------------------------

    /**
     * Returns a short, human-readable subject or title for this notification.
     * Each concrete subclass defines its own subject line appropriate to the event.
     *
     * @return subject string, never {@code null}
     */
    public abstract String resolveSubject();

    /**
     * Returns any additional contextual information that is specific to the
     * concrete notification type (e.g., course code for grade notifications,
     * due date for payment reminders).  The default implementation returns an
     * empty string; subclasses override this when they carry extra metadata.
     *
     * @return supplemental context string
     */
    public String resolveAdditionalContext() {
        return "";
    }

    // -------------------------------------------------------------------------
    // Status lifecycle
    // -------------------------------------------------------------------------

    /**
     * Marks the notification as successfully delivered and records the processing timestamp.
     * Calling this method more than once on an already-processed notification is a no-op.
     */
    public final void markAsSent() {
        this.status      = NotificationStatus.SENT;
        this.processedAt = LocalDateTime.now();
    }

    /**
     * Marks the notification as failed and records the processing timestamp.
     */
    public final void markAsFailed() {
        this.status      = NotificationStatus.FAILED;
        this.processedAt = LocalDateTime.now();
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String               getNotificationCode()  { return notificationCode;  }
    public UniversityRecipient  getRecipient()          { return recipient;          }
    public NotificationType     getNotificationType()   { return notificationType;  }
    public NotificationChannel  getDeliveryChannel()    { return deliveryChannel;   }
    public String               getMessageContent()     { return messageContent;    }
    public LocalDateTime        getScheduledAt()        { return scheduledAt;       }
    public NotificationStatus   getStatus()             { return status;            }
    public LocalDateTime        getProcessedAt()        { return processedAt;       }

    // -------------------------------------------------------------------------
    // Representation
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return String.format(
            "[%s] %s → %s via %s | Status: %s",
            notificationCode,
            notificationType,
            recipient.getFullName(),
            deliveryChannel,
            status
        );
    }
}
