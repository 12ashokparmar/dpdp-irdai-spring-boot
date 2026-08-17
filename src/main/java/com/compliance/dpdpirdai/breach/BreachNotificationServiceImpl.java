package com.compliance.dpdpirdai.breach;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Default implementation: logs at WARN level so a breach is impossible to miss in your
 * monitoring pipeline. This is a starting point, not a compliant end state — supply your
 * own {@code BreachNotificationService} bean (it will override this one, see
 * {@code @ConditionalOnMissingBean} in the autoconfiguration) wired to your actual
 * Board-filing channel and principal-notification gateway (email/SMS).
 */
public class BreachNotificationServiceImpl implements BreachNotificationService {

    private static final Logger log = LoggerFactory.getLogger(BreachNotificationServiceImpl.class);

    @Override
    public void raiseImmediateAlert(BreachDetails details) {
        log.warn("[DPDP BREACH ALERT] id={} detectedAt={} description={} - stage 1 'without delay' alert. "
                        + "Detailed report to the Data Protection Board is due by {}.",
                details.getBreachId(), details.getDetectedAt(), details.getDescription(),
                BreachClock.boardReportDeadline(details.getDetectedAt()));
    }

    @Override
    public void submitDetailedReport(BreachDetails details) {
        log.warn("[DPDP BREACH REPORT] id={} affectedPrincipals={} natureOfData={} rootCause={} overdue={} "
                        + "- submit via the Data Protection Board's notification channel.",
                details.getBreachId(),
                details.getAffectedDataPrincipalIds() != null ? details.getAffectedDataPrincipalIds().size() : 0,
                details.getNatureOfData(), details.getRootCause(),
                BreachClock.isOverdue(details.getDetectedAt()));
    }

    @Override
    public void notifyAffectedPrincipals(BreachDetails details) {
        log.warn("[DPDP BREACH - PRINCIPAL NOTICE] id={} principalCount={} - wire this method to your "
                        + "email/SMS notification gateway to notify each affected data principal.",
                details.getBreachId(),
                details.getAffectedDataPrincipalIds() != null ? details.getAffectedDataPrincipalIds().size() : 0);
    }
}
