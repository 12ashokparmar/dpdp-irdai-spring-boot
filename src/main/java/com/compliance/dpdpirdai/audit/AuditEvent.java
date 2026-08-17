package com.compliance.dpdpirdai.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "dpdp_audit_event")
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String action;

    private String dataPrincipalId;

    private String performedBy;

    @Column(nullable = false)
    private Instant occurredAt;

    @Lob
    private String arguments;

    /** SUCCESS or FAILURE */
    @Column(nullable = false)
    private String outcome;

    @Lob
    private String failureReason;

    protected AuditEvent() {
        // JPA
    }

    public AuditEvent(String action, String dataPrincipalId, String performedBy, Instant occurredAt,
                       String arguments, String outcome, String failureReason) {
        this.action = action;
        this.dataPrincipalId = dataPrincipalId;
        this.performedBy = performedBy;
        this.occurredAt = occurredAt;
        this.arguments = arguments;
        this.outcome = outcome;
        this.failureReason = failureReason;
    }

    public String getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getDataPrincipalId() {
        return dataPrincipalId;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getArguments() {
        return arguments;
    }

    public String getOutcome() {
        return outcome;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
