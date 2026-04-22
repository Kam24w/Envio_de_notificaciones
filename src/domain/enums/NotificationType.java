package com.university.notifications.domain.enums;

/**
 * Classifies the academic or administrative purpose of a university notification.
 * New types (e.g., SCHOLARSHIP_AWARD, LIBRARY_OVERDUE) can be added here
 * without touching existing notification or dispatch logic.
 */
public enum NotificationType {

    /** Informs the student that grades for a course have been published. */
    GRADE_PUBLICATION,

    /** Reminds the student of an upcoming or overdue tuition payment. */
    TUITION_PAYMENT_REMINDER,

    /** Alerts enrolled students that a scheduled class has been cancelled. */
    CLASS_CANCELLATION,

    /** Confirms the student's registration for an academic event or workshop. */
    ACADEMIC_EVENT_REGISTRATION
}
