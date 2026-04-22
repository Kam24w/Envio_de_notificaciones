package com.university.notifications.domain.enums;

/**
 * Represents the lifecycle status of a university notification.
 * A notification begins as PENDING, transitions to SENT on successful delivery,
 * or FAILED if delivery could not be completed.
 */
public enum NotificationStatus {

    /** The notification has been created and is awaiting delivery. */
    PENDING,

    /** The notification was successfully delivered through the designated channel. */
    SENT,

    /** Delivery was attempted but could not be completed due to an error. */
    FAILED
}
