package com.university.notifications.domain.model;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationType;

/**
 * Notification sent to a student when grades have been published for a specific course.
 *
 * <p>Extends {@link UniversityNotification} with course-level metadata.
 * The presence of {@code courseCode} and {@code courseName} allows downstream
 * systems (e.g., the email dispatcher) to produce richer, context-aware messages
 * without storing generic free-text fields in the base class.</p>
 */
public final class GradePublicationNotification extends UniversityNotification {

    private final String courseCode;
    private final String courseName;
    private final String academicPeriod; // e.g., "2025-1" or "Spring 2025"

    /**
     * @param recipient       the student whose grades have been published
     * @param deliveryChannel channel through which this alert will be sent
     * @param courseCode      official course identifier (e.g., "CS-401")
     * @param courseName      human-readable course name (e.g., "Software Engineering")
     * @param academicPeriod  academic period to which the grades belong
     */
    public GradePublicationNotification(
            UniversityRecipient recipient,
            NotificationChannel deliveryChannel,
            String              courseCode,
            String              courseName,
            String              academicPeriod) {

        super(
            recipient,
            NotificationType.GRADE_PUBLICATION,
            deliveryChannel,
            buildMessage(recipient.getFullName(), courseName, academicPeriod)
        );

        this.courseCode     = courseCode;
        this.courseName     = courseName;
        this.academicPeriod = academicPeriod;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations
    // -------------------------------------------------------------------------

    @Override
    public String resolveSubject() {
        return String.format("Grades Published – %s (%s)", courseName, academicPeriod);
    }

    @Override
    public String resolveAdditionalContext() {
        return String.format("Course: %s | %s | Period: %s", courseCode, courseName, academicPeriod);
    }

    // -------------------------------------------------------------------------
    // Type-specific accessors
    // -------------------------------------------------------------------------

    public String getCourseCode()     { return courseCode;     }
    public String getCourseName()     { return courseName;     }
    public String getAcademicPeriod() { return academicPeriod; }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String buildMessage(String name, String course, String period) {
        return String.format(
            "Dear %s, your grades for '%s' in period %s have been published. " +
            "Please log in to the academic portal to review your results.",
            name, course, period
        );
    }
}
