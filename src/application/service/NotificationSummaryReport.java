package com.university.notifications.application.service;

import com.university.notifications.domain.enums.NotificationChannel;
import com.university.notifications.domain.enums.NotificationStatus;
import com.university.notifications.domain.enums.NotificationType;
import com.university.notifications.domain.model.UniversityNotification;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Value object that aggregates notification statistics for reporting and monitoring.
 *
 * <p>Provides a read-only, pre-computed snapshot of system activity across
 * all channels and notification types. Useful for dashboards, audit logs,
 * and operations teams who need a quick health overview.</p>
 */
public final class NotificationSummaryReport {

    private final int                                  totalCount;
    private final Map<NotificationStatus, Long>        countByStatus;
    private final Map<NotificationChannel, Long>       countByChannel;
    private final Map<NotificationType, Long>          countByType;
    private final long                                 successRate; // percentage, 0–100

    /**
     * Builds a summary report from the provided list of notifications.
     *
     * @param notifications the full dataset to aggregate
     * @return an immutable summary report instance
     */
    public static NotificationSummaryReport from(List<UniversityNotification> notifications) {
        int total = notifications.size();

        Map<NotificationStatus, Long> byStatus = notifications.stream()
                .collect(Collectors.groupingBy(
                        UniversityNotification::getStatus, Collectors.counting()));

        Map<NotificationChannel, Long> byChannel = notifications.stream()
                .collect(Collectors.groupingBy(
                        UniversityNotification::getDeliveryChannel, Collectors.counting()));

        Map<NotificationType, Long> byType = notifications.stream()
                .collect(Collectors.groupingBy(
                        UniversityNotification::getNotificationType, Collectors.counting()));

        long sentCount = byStatus.getOrDefault(NotificationStatus.SENT, 0L);
        long rate      = total > 0 ? (sentCount * 100L / total) : 0L;

        return new NotificationSummaryReport(total, byStatus, byChannel, byType, rate);
    }

    private NotificationSummaryReport(
            int                            totalCount,
            Map<NotificationStatus, Long>  countByStatus,
            Map<NotificationChannel, Long> countByChannel,
            Map<NotificationType, Long>    countByType,
            long                           successRate) {

        this.totalCount     = totalCount;
        this.countByStatus  = Map.copyOf(countByStatus);
        this.countByChannel = Map.copyOf(countByChannel);
        this.countByType    = Map.copyOf(countByType);
        this.successRate    = successRate;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public int                            getTotalCount()     { return totalCount;     }
    public Map<NotificationStatus, Long>  getCountByStatus()  { return countByStatus;  }
    public Map<NotificationChannel, Long> getCountByChannel() { return countByChannel; }
    public Map<NotificationType, Long>    getCountByType()    { return countByType;    }
    public long                           getSuccessRate()    { return successRate;    }

    // -------------------------------------------------------------------------
    // Pretty-print
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║         UNIVERSITY NOTIFICATION SYSTEM – REPORT          ║\n");
        sb.append("╠══════════════════════════════════════════════════════════╣\n");
        sb.append(String.format("║  Total notifications  : %-32d ║%n", totalCount));
        sb.append(String.format("║  Delivery success rate: %-31s ║%n", successRate + "%"));
        sb.append("╠══════════════════════════════════════════════════════════╣\n");
        sb.append("║  BY STATUS                                               ║\n");
        countByStatus.forEach((status, count) ->
            sb.append(String.format("║    %-20s: %-30d ║%n", status, count)));
        sb.append("╠══════════════════════════════════════════════════════════╣\n");
        sb.append("║  BY CHANNEL                                              ║\n");
        countByChannel.forEach((channel, count) ->
            sb.append(String.format("║    %-20s: %-30d ║%n", channel, count)));
        sb.append("╠══════════════════════════════════════════════════════════╣\n");
        sb.append("║  BY NOTIFICATION TYPE                                    ║\n");
        countByType.forEach((type, count) ->
            sb.append(String.format("║    %-20s: %-30d ║%n",
                type.name().replace("_", " "), count)));
        sb.append("╚══════════════════════════════════════════════════════════╝");
        return sb.toString();
    }
}
