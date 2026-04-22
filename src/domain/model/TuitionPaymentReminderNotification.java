package com.university.notifications.domain.model;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Notification reminding a student or guardian that a tuition payment is due.
 *
 * <p>Carries financial-specific fields ({@code amountDue}, {@code dueDate}) that
 * would be meaningless in the base class but are essential for the payment-reminder
 * use case. Channel dispatchers can call {@link #getAmountDue()} and
 * {@link #getDueDate()} to produce payment-link-aware messages.</p>
 */
public final class TuitionPaymentReminderNotification extends UniversityNotification {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    private final BigDecimal amountDue;
    private final LocalDate  dueDate;
    private final String     paymentReference;

    /**
     * @param recipient        the student or responsible party to notify
     * @param deliveryChannel  channel through which the reminder will be sent
     * @param amountDue        total amount outstanding
     * @param dueDate          date by which payment must be received
     * @param paymentReference unique reference number for the transaction
     */
    public TuitionPaymentReminderNotification(
            UniversityRecipient recipient,
            NotificationChannel deliveryChannel,
            BigDecimal          amountDue,
            LocalDate           dueDate,
            String              paymentReference) {

        super(
            recipient,
            NotificationType.TUITION_PAYMENT_REMINDER,
            deliveryChannel,
            buildMessage(recipient.getFullName(), amountDue, dueDate)
        );

        this.amountDue        = amountDue;
        this.dueDate          = dueDate;
        this.paymentReference = paymentReference;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations
    // -------------------------------------------------------------------------

    @Override
    public String resolveSubject() {
        return String.format("Tuition Payment Reminder – Due %s", dueDate.format(DATE_FORMAT));
    }

    @Override
    public String resolveAdditionalContext() {
        return String.format(
            "Amount Due: $%.2f | Due Date: %s | Ref: %s",
            amountDue, dueDate.format(DATE_FORMAT), paymentReference
        );
    }

    // -------------------------------------------------------------------------
    // Type-specific accessors
    // -------------------------------------------------------------------------

    public BigDecimal getAmountDue()        { return amountDue;        }
    public LocalDate  getDueDate()          { return dueDate;          }
    public String     getPaymentReference() { return paymentReference; }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String buildMessage(String name, BigDecimal amount, LocalDate due) {
        return String.format(
            "Dear %s, this is a reminder that a tuition payment of $%.2f is due on %s. " +
            "Please complete your payment through the university finance portal to avoid late fees.",
            name, amount, due.format(DATE_FORMAT)
        );
    }
}
