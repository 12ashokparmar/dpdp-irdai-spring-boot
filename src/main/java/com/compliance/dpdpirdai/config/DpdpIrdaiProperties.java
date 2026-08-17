package com.compliance.dpdpirdai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "compliance.dpdp")
public class DpdpIrdaiProperties {

    /** Base64-encoded 256-bit AES key used to encrypt/decrypt {@code @PersonalData} fields. Required. */
    private String encryptionKey;

    /** Turns the {@code @RequiresConsent} enforcement aspect on/off. Default true. */
    private boolean consentEnforcementEnabled = true;

    /** Turns the {@code @AuditAccess} logging aspect on/off. Default true. */
    private boolean auditEnabled = true;

    public String getEncryptionKey() {
        return encryptionKey;
    }

    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }

    public boolean isConsentEnforcementEnabled() {
        return consentEnforcementEnabled;
    }

    public void setConsentEnforcementEnabled(boolean consentEnforcementEnabled) {
        this.consentEnforcementEnabled = consentEnforcementEnabled;
    }

    public boolean isAuditEnabled() {
        return auditEnabled;
    }

    public void setAuditEnabled(boolean auditEnabled) {
        this.auditEnabled = auditEnabled;
    }
}
