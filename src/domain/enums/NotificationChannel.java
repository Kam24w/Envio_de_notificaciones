package com.university.notifications.domain.enums;

/**
 * Enumerates the supported communication channels for delivering university notifications.
 * New channels (e.g., WHATSAPP, TELEGRAM) can be added here without modifying existing logic.
 */
public enum NotificationChannel {

    /** Standard electronic mail delivery. */
    EMAIL,

    /** Short Message Service text delivery via mobile carrier. */
    SMS,

    /** Mobile application push notification delivery. */
    PUSH_NOTIFICATION
}
