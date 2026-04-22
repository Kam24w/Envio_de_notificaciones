package com.university.notifications.domain.model;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Confirmation notification sent when a student successfully registers
 * for an academic event such as a workshop, symposium, or seminar.
 *
 * <p>Provides all event logistics (venue, date/time, seat code) so the
 * student has everything needed to attend without further lookups.</p>
 */
public final class AcademicEventRegistrationNotification extends UniversityNotification {

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' h:mm a");

    private final String        eventName;
    private final LocalDateTime eventDateTime;
    private final String        venue;
    private final String        registrationCode;

    /**
     * @param recipient          registered student
     * @param deliveryChannel    channel for the confirmation
     * @param eventName          full name of the academic event
     * @param eventDateTime      date and time the event will take place
     * @param venue              physical or virtual location
     * @param registrationCode   unique seat/ticket identifier for check-in
     */
    public AcademicEventRegistrationNotification(
            UniversityRecipient recipient,
            NotificationChannel deliveryChannel,
            String              eventName,
            LocalDateTime       eventDateTime,
            String              venue,
            String              registrationCode) {

        super(
            recipient,
            NotificationType.ACADEMIC_EVENT_REGISTRATION,
            deliveryChannel,
            buildMessage(recipient.getFullName(), eventName, eventDateTime, venue, registrationCode)
        );

        this.eventName        = eventName;
        this.eventDateTime    = eventDateTime;
        this.venue            = venue;
        this.registrationCode = registrationCode;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations
    // -------------------------------------------------------------------------

    @Override
    public String resolveSubject() {
        return String.format("Registration Confirmed – %s", eventName);
    }

    @Override
    public String resolveAdditionalContext() {
        return String.format(
            "Event: %s | Date: %s | Venue: %s | Registration Code: %s",
            eventName, eventDateTime.format(DATETIME_FORMAT), venue, registrationCode
        );
    }

    // -------------------------------------------------------------------------
    // Type-specific accessors
    // -------------------------------------------------------------------------

    public String        getEventName()        { return eventName;        }
    public LocalDateTime getEventDateTime()    { return eventDateTime;    }
    public String        getVenue()            { return venue;            }
    public String        getRegistrationCode() { return registrationCode; }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String buildMessage(
            String name, String event, LocalDateTime dateTime, String venue, String code) {

        return String.format(
            "Dear %s, your registration for '%s' on %s at %s is confirmed. " +
            "Your registration code is: %s. Please present this code at check-in.",
            name, event, dateTime.format(DATETIME_FORMAT), venue, code
        );
    }
}
