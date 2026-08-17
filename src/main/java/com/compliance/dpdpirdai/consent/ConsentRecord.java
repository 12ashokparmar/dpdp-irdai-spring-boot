package com.compliance.dpdpirdai.consent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A single consent grant or withdrawal for one data principal and one processing purpose.
 * Every call to {@code ConsentService.recordConsent(...)} or {@code withdrawConsent(...)}
 * appends a new row, so the table doubles as an audit-ready consent history.
 */
@Entity
@Table(
        name = "dpdp_consent_record",
        indexes = @Index(name = "idx_consent_principal_purpose", columnList = "dataPrincipalId,purpose")
)
public class ConsentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String dataPrincipalId;

    @Column(nullable = false)
    private String purpose;

    @Column(nullable = false)
    private boolean consentGiven;

    @Column(nullable = false)
    private Instant consentTimestamp;

    private Instant withdrawnTimestamp;

    private Instant expiresAt;

    private String consentArtifactVersion;

    /** Reference id from a registered DPDP Consent Manager, when consent is routed through one. */
    private String consentManagerId;

    protected ConsentRecord() {
        // JPA
    }

    public ConsentRecord(String dataPrincipalId, String purpose, boolean consentGiven,
                          Instant consentTimestamp, Instant expiresAt, String consentArtifactVersion) {
        this.dataPrincipalId = dataPrincipalId;
        this.purpose = purpose;
        this.consentGiven = consentGiven;
        this.consentTimestamp = consentTimestamp;
        this.expiresAt = expiresAt;
        this.consentArtifactVersion = consentArtifactVersion;
    }

    public String getId() {
        return id;
    }

    public String getDataPrincipalId() {
        return dataPrincipalId;
    }

    public String getPurpose() {
        return purpose;
    }

    public boolean isConsentGiven() {
        return consentGiven;
    }

    public void setConsentGiven(boolean consentGiven) {
        this.consentGiven = consentGiven;
    }

    public Instant getConsentTimestamp() {
        return consentTimestamp;
    }

    public Instant getWithdrawnTimestamp() {
        return withdrawnTimestamp;
    }

    public void setWithdrawnTimestamp(Instant withdrawnTimestamp) {
        this.withdrawnTimestamp = withdrawnTimestamp;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public String getConsentArtifactVersion() {
        return consentArtifactVersion;
    }

    public String getConsentManagerId() {
        return consentManagerId;
    }

    public void setConsentManagerId(String consentManagerId) {
        this.consentManagerId = consentManagerId;
    }
}
