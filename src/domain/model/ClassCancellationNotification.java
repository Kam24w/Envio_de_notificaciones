package com.university.notifications.domain.model;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Notification alerting a student that a scheduled class session has been cancelled.
 *
 * <p>Includes the specific session datetime, classroom, and an optional reason
 * so students have full context without needing to check the academic portal.</p>
 */
public final class ClassCancellationNotification extends UniversityNotification {

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' h:mm a");

    private final String        courseCode;
    private final String        courseName;
    private final LocalDateTime cancelledSessionDateTime;
    private final String        classroom;
    private final String        cancellationReason;

    /**
     * @param recipient                 enrolled student to notify
     * @param deliveryChannel           channel for the alert
     * @param courseCode                official course identifier
     * @param courseName                human-readable course name
     * @param cancelledSessionDateTime  date and time of the cancelled session
     * @param classroom                 original room/building assignment
     * @param cancellationReason        brief explanation (e.g., "Professor illness")
     */
    public ClassCancellationNotification(
            UniversityRecipient recipient,
            NotificationChannel deliveryChannel,
            String              courseCode,
            String              courseName,
            LocalDateTime       cancelledSessionDateTime,
            String              classroom,
            String              cancellationReason) {

        super(
            recipient,
            NotificationType.CLASS_CANCELLATION,
            deliveryChannel,
            buildMessage(recipient.getFullName(), courseName, cancelledSessionDateTime, cancellationReason)
        );

        this.courseCode               = courseCode;
        this.courseName               = courseName;
        this.cancelledSessionDateTime = cancelledSessionDateTime;
        this.classroom                = classroom;
        this.cancellationReason       = cancellationReason;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations
    // -------------------------------------------------------------------------

    @Override
    public String resolveSubject() {
        return String.format("Class Cancellation – %s on %s",
            courseName,
            cancelledSessionDateTime.format(DateTimeFormatter.ofPattern("MMM dd"))
        );
    }

    @Override
    public String resolveAdditionalContext() {
        return String.format(
            "Course: %s | %s | Session: %s | Room: %s | Reason: %s",
            courseCode, courseName,
            cancelledSessionDateTime.format(DATETIME_FORMAT),
            classroom, cancellationReason
        );
    }

    // -------------------------------------------------------------------------
    // Type-specific accessors
    // -------------------------------------------------------------------------

    public String        getCourseCode()               { return courseCode;               }
    public String        getCourseName()               { return courseName;               }
    public LocalDateTime getCancelledSessionDateTime() { return cancelledSessionDateTime; }
    public String        getClassroom()                { return classroom;                }
    public String        getCancellationReason()       { return cancellationReason;       }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String buildMessage(
            String name, String course, LocalDateTime session, String reason) {

        return String.format(
            "Dear %s, the %s class scheduled for %s has been cancelled. Reason: %s. " +
            "Please check the academic portal for rescheduling information.",
            name, course, session.format(DATETIME_FORMAT), reason
        );
    }
}
