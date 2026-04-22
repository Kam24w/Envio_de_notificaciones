package com.university.notifications.infrastructure.channel;

import com.university.notifications.domain.model.UniversityNotification;
import com.university.notifications.domain.port.NotificationDispatcher;
import com.university.notifications.domain.port.NotificationDispatchException;

/**
 * Concrete {@link NotificationDispatcher} for the email channel.
 *
 * <p>In a production system this class would integrate with an SMTP provider
 * (e.g., SendGrid, Amazon SES, or Jakarta Mail). Here the infrastructure logic
 * is simulated so the design and contracts are fully demonstrable without
 * external dependencies.</p>
 *
 * <h2>What a real implementation would add</h2>
 * <ul>
 *   <li>SMTP connection pool or REST client for the email gateway</li>
 *   <li>HTML template rendering (e.g., Thymeleaf, Freemarker)</li>
 *   <li>Attachment support and MIME multipart construction</li>
 *   <li>Retry logic with exponential back-off</li>
 *   <li>Bounce and delivery-receipt webhook handling</li>
 * </ul>
 */
public final class EmailNotificationDispatcher implements NotificationDispatcher {

    private static final String CHANNEL_LABEL = "EMAIL";

    // In production these would be injected via constructor / DI framework
    private final String senderAddress;
    private final String senderName;

    public EmailNotificationDispatcher(String senderAddress, String senderName) {
        this.senderAddress = senderAddress;
        this.senderName    = senderName;
    }

    // -------------------------------------------------------------------------
    // NotificationDispatcher implementation
    // -------------------------------------------------------------------------

    @Override
    public boolean dispatch(UniversityNotification notification)
            throws NotificationDispatchException {

        validateEmailAddress(notification);

        String recipient  = notification.getRecipient().getEmailAddress();
        String subject    = notification.resolveSubject();
        String body       = composeEmailBody(notification);

        // ── Simulated SMTP transmission ─────────────────────────────────────
        System.out.println("┌─ [EMAIL DISPATCHER] ─────────────────────────────────────────");
        System.out.printf ("│  From    : %s <%s>%n", senderName, senderAddress);
        System.out.printf ("│  To      : %s <%s>%n",
                notification.getRecipient().getFullName(), recipient);
        System.out.printf ("│  Subject : %s%n", subject);
        System.out.printf ("│  Code    : %s%n", notification.getNotificationCode());
        System.out.printf ("│  Body    :%n│%n│  %s%n", body.replace("\n", "\n│  "));
        if (!notification.resolveAdditionalContext().isEmpty()) {
            System.out.printf("│%n│  Context : %s%n", notification.resolveAdditionalContext());
        }
        System.out.println("└──────────────────────────────────────────────────────────────");
        // ── End simulated transmission ──────────────────────────────────────

        return true; // Simulate successful delivery acknowledgement
    }

    @Override
    public String getChannelLabel() {
        return CHANNEL_LABEL;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void validateEmailAddress(UniversityNotification notification) {
        String email = notification.getRecipient().getEmailAddress();
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new NotificationDispatchException(
                CHANNEL_LABEL,
                notification.getNotificationCode(),
                String.format("Recipient '%s' has no valid email address registered.",
                    notification.getRecipient().getFullName())
            );
        }
    }

    private String composeEmailBody(UniversityNotification notification) {
        return String.format(
            "%s%n%n" +
            "— This is an automated message from the University Notification System.%n" +
            "  Please do not reply to this email.%n" +
            "  Contact the registrar's office if you have questions.",
            notification.getMessageContent()
        );
    }
}
