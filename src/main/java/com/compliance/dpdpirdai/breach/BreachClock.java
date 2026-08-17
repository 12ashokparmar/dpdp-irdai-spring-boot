package com.compliance.dpdpirdai.breach;

import java.time.Duration;
import java.time.Instant;

/**
 * Deadline math for the DPDP Rules, 2025 (Rule 7) two-stage breach-notification process:
 * an initial "without delay" alert to the Data Protection Board, followed by a detailed
 * report due within 72 hours of becoming aware of the breach. Confirm current figures
 * against Rule 7 and any Board circulars before relying on this in production — the
 * DPDP Rules are in a phased rollout through May 2027.
 */
public final class BreachClock {

    public static final Duration BOARD_DETAILED_REPORT_WINDOW = Duration.ofHours(72);

    private BreachClock() {
    }

    public static Instant boardReportDeadline(Instant detectedAt) {
        return detectedAt.plus(BOARD_DETAILED_REPORT_WINDOW);
    }

    public static Duration timeRemaining(Instant detectedAt) {
        Duration remaining = Duration.between(Instant.now(), boardReportDeadline(detectedAt));
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    public static boolean isOverdue(Instant detectedAt) {
        return Instant.now().isAfter(boardReportDeadline(detectedAt));
    }
}
