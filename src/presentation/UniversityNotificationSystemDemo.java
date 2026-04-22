package com.university.notifications.presentation;

import com.university.notifications.application.service.NotificationDeliveryResult;
import com.university.notifications.application.service.NotificationOrchestrationService;
import com.university.notifications.application.service.NotificationSummaryReport;
import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.model.*;
import com.university.notifications.infrastructure.factory.NotificationDispatcherFactory;
import com.university.notifications.infrastructure.repository.InMemoryNotificationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entry point demonstrating all capabilities of the University Notification System.
 *
 * <p>This class acts as the <em>composition root</em>: it wires all dependencies
 * together and exercises every notification type across multiple delivery channels.
 * In a Spring Boot application this wiring would be handled by the IoC container;
 * here it is explicit to keep the demo framework-agnostic.</p>
 *
 * <h2>Scenarios covered</h2>
 * <ol>
 *   <li>Grade publication → Email</li>
 *   <li>Tuition payment reminder → SMS</li>
 *   <li>Class cancellation → Push notification</li>
 *   <li>Academic event registration → Email</li>
 *   <li>Grade publication → SMS (demonstrating polymorphism across channels)</li>
 *   <li>Tuition reminder → Push (multi-channel for same notification type)</li>
 *   <li>Batch dispatch for a mass class-cancellation alert</li>
 *   <li>Failed dispatch due to missing contact info (error handling)</li>
 *   <li>Recipient notification history query</li>
 *   <li>Summary report generation</li>
 * </ol>
 */
public final class UniversityNotificationSystemDemo {

    public static void main(String[] args) {

        // ── 1. Composition Root ──────────────────────────────────────────────
        printSection("SYSTEM INITIALISATION");

        InMemoryNotificationRepository repository = new InMemoryNotificationRepository();
        NotificationDispatcherFactory  factory    = new NotificationDispatcherFactory();
        NotificationOrchestrationService service  =
                new NotificationOrchestrationService(factory, repository);

        System.out.println("  ✔ Dispatcher factory initialised with channels: EMAIL, SMS, PUSH_NOTIFICATION");
        System.out.println("  ✔ In-memory notification repository ready");
        System.out.println("  ✔ Orchestration service wired and ready\n");

        // ── 2. Build recipients ──────────────────────────────────────────────
        printSection("BUILDING RECIPIENTS");

        UniversityRecipient maria = new UniversityRecipient.Builder("STU-1001", "Maria González")
                .emailAddress("m.gonzalez@students.university.edu")
                .phoneNumber("+573001234567")
                .deviceToken("fcm_token_A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P6")
                .build();

        UniversityRecipient carlos = new UniversityRecipient.Builder("STU-1002", "Carlos Ramírez")
                .emailAddress("c.ramirez@students.university.edu")
                .phoneNumber("+573007654321")
                .deviceToken("fcm_token_Z9Y8X7W6V5U4T3S2R1Q0P9O8N7M6L5K4")
                .build();

        UniversityRecipient sofia = new UniversityRecipient.Builder("STU-1003", "Sofía Martínez")
                .emailAddress("s.martinez@students.university.edu")
                // No phone number registered – will trigger a failure scenario
                .deviceToken("fcm_token_S1O2F3I4A5M6A7R8T9I0N1E2Z3A4B5C6")
                .build();

        System.out.printf("  ✔ Recipient created: %s%n", maria);
        System.out.printf("  ✔ Recipient created: %s%n", carlos);
        System.out.printf("  ✔ Recipient created: %s (no phone – for failure scenario)%n%n", sofia);

        // ── 3. SCENARIO 1 – Grade Publication via Email ──────────────────────
        printSection("SCENARIO 1 – Grade Publication → EMAIL");

        GradePublicationNotification gradeEmailNotification =
                new GradePublicationNotification(
                        maria,
                        NotificationChannel.EMAIL,
                        "CS-401", "Software Engineering", "2025-1"
                );

        NotificationDeliveryResult result1 = service.send(gradeEmailNotification);
        printResult(result1);

        // ── 4. SCENARIO 2 – Grade Publication via SMS (same type, new channel) ─
        printSection("SCENARIO 2 – Grade Publication → SMS  [polymorphism: same type, different channel]");

        GradePublicationNotification gradeSmsNotification =
                new GradePublicationNotification(
                        carlos,
                        NotificationChannel.SMS,
                        "MATH-201", "Calculus II", "2025-1"
                );

        NotificationDeliveryResult result2 = service.send(gradeSmsNotification);
        printResult(result2);

        // ── 5. SCENARIO 3 – Tuition Payment Reminder via SMS ────────────────
        printSection("SCENARIO 3 – Tuition Payment Reminder → SMS");

        TuitionPaymentReminderNotification paymentSmsNotification =
                new TuitionPaymentReminderNotification(
                        carlos,
                        NotificationChannel.SMS,
                        new BigDecimal("4_250.00".replace("_", "")),
                        LocalDate.of(2025, 8, 15),
                        "PAY-2025-09841"
                );

        NotificationDeliveryResult result3 = service.send(paymentSmsNotification);
        printResult(result3);

        // ── 6. SCENARIO 4 – Tuition Payment Reminder via Push ───────────────
        printSection("SCENARIO 4 – Tuition Payment Reminder → PUSH  [same type, different channel]");

        TuitionPaymentReminderNotification paymentPushNotification =
                new TuitionPaymentReminderNotification(
                        maria,
                        NotificationChannel.PUSH_NOTIFICATION,
                        new BigDecimal("3_800.00".replace("_", "")),
                        LocalDate.of(2025, 8, 30),
                        "PAY-2025-09902"
                );

        NotificationDeliveryResult result4 = service.send(paymentPushNotification);
        printResult(result4);

        // ── 7. SCENARIO 5 – Class Cancellation via Push ─────────────────────
        printSection("SCENARIO 5 – Class Cancellation → PUSH");

        ClassCancellationNotification cancellationPushNotification =
                new ClassCancellationNotification(
                        maria,
                        NotificationChannel.PUSH_NOTIFICATION,
                        "CS-401", "Software Engineering",
                        LocalDateTime.of(2025, 7, 22, 8, 0),
                        "Building A – Room 301",
                        "Professor illness"
                );

        NotificationDeliveryResult result5 = service.send(cancellationPushNotification);
        printResult(result5);

        // ── 8. SCENARIO 6 – Academic Event Registration via Email ────────────
        printSection("SCENARIO 6 – Academic Event Registration → EMAIL");

        AcademicEventRegistrationNotification eventEmailNotification =
                new AcademicEventRegistrationNotification(
                        carlos,
                        NotificationChannel.EMAIL,
                        "International AI Symposium 2025",
                        LocalDateTime.of(2025, 9, 10, 9, 0),
                        "Main Auditorium – Block C",
                        "EVT-7891-XQ"
                );

        NotificationDeliveryResult result6 = service.send(eventEmailNotification);
        printResult(result6);

        // ── 9. SCENARIO 7 – BATCH: Mass class-cancellation alert ─────────────
        printSection("SCENARIO 7 – BATCH DISPATCH: Mass Cancellation Alert for Multiple Students");

        List<UniversityNotification> batchNotifications = List.of(
                new ClassCancellationNotification(
                        maria, NotificationChannel.EMAIL,
                        "PHYS-301", "Quantum Mechanics",
                        LocalDateTime.of(2025, 7, 25, 10, 0),
                        "Science Building – Lab 2", "Laboratory equipment failure"
                ),
                new ClassCancellationNotification(
                        carlos, NotificationChannel.SMS,
                        "PHYS-301", "Quantum Mechanics",
                        LocalDateTime.of(2025, 7, 25, 10, 0),
                        "Science Building – Lab 2", "Laboratory equipment failure"
                ),
                new ClassCancellationNotification(
                        sofia, NotificationChannel.PUSH_NOTIFICATION,
                        "PHYS-301", "Quantum Mechanics",
                        LocalDateTime.of(2025, 7, 25, 10, 0),
                        "Science Building – Lab 2", "Laboratory equipment failure"
                )
        );

        List<NotificationDeliveryResult> batchResults = service.sendBatch(batchNotifications);
        System.out.printf("  Batch of %d notifications dispatched:%n", batchResults.size());
        batchResults.forEach(r -> System.out.printf("    %s%n", r));

        // ── 10. SCENARIO 8 – FAILURE: Missing phone number for SMS ──────────
        printSection("SCENARIO 8 – FAILURE HANDLING: SMS to recipient with no phone number");

        TuitionPaymentReminderNotification failedSmsNotification =
                new TuitionPaymentReminderNotification(
                        sofia,                            // ← no phone registered
                        NotificationChannel.SMS,
                        new BigDecimal("2_100.00".replace("_", "")),
                        LocalDate.of(2025, 9, 1),
                        "PAY-2025-10057"
                );

        NotificationDeliveryResult result8 = service.send(failedSmsNotification);
        printResult(result8);
        System.out.printf("  → Notification status in store: %s%n",
                failedSmsNotification.getStatus());

        // ── 11. SCENARIO 9 – Query: Recipient history ────────────────────────
        printSection("SCENARIO 9 – QUERY: All notifications for Carlos Ramírez");

        List<UniversityNotification> carlosHistory =
                service.getNotificationsForRecipient("STU-1002");

        System.out.printf("  Found %d notification(s) for Carlos Ramírez:%n", carlosHistory.size());
        carlosHistory.forEach(n -> System.out.printf(
                "    • [%s] %-30s | Channel: %-18s | Status: %s%n",
                n.getNotificationCode().substring(0, 8) + "...",
                n.getNotificationType(),
                n.getDeliveryChannel(),
                n.getStatus()
        ));

        // ── 12. SCENARIO 10 – Summary Report ────────────────────────────────
        printSection("SCENARIO 10 – SYSTEM SUMMARY REPORT");

        NotificationSummaryReport report =
                NotificationSummaryReport.from(service.getAllNotifications());
        System.out.println(report);

        // ── 13. Final delivery results recap ────────────────────────────────
        printSection("COMPLETE DELIVERY RESULTS RECAP");
        List.of(result1, result2, result3, result4, result5, result6, result8)
                .forEach(r -> System.out.printf("  %s%n", r));

        batchResults.forEach(r -> System.out.printf("  %s%n", r));
    }

    // -------------------------------------------------------------------------
    // Console formatting helpers
    // -------------------------------------------------------------------------

    private static void printSection(String title) {
        System.out.println();
        System.out.println("═".repeat(66));
        System.out.printf("  %s%n", title);
        System.out.println("═".repeat(66));
        System.out.println();
    }

    private static void printResult(NotificationDeliveryResult result) {
        System.out.println();
        System.out.printf("  RESULT → %s%n%n", result);
    }
}
