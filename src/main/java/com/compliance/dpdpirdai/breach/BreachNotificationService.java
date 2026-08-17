package com.compliance.dpdpirdai.breach;

public interface BreachNotificationService {

    /** Stage 1 — the immediate "without delay" alert to the Data Protection Board. */
    void raiseImmediateAlert(BreachDetails details);

    /** Stage 2 — the detailed report, due within 72 hours of detection (see {@link BreachClock}). */
    void submitDetailedReport(BreachDetails details);

    /** Notifies each affected data principal individually. */
    void notifyAffectedPrincipals(BreachDetails details);
}
