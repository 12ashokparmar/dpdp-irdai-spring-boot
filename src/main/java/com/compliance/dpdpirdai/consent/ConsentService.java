package com.compliance.dpdpirdai.consent;

import java.util.List;

public interface ConsentService {

    /**
     * Records a new consent grant. {@code validForDays} may be null for consent that
     * doesn't expire on its own (still revocable via {@link #withdrawConsent}).
     */
    ConsentRecord recordConsent(String dataPrincipalId, String purpose, String consentArtifactVersion, Integer validForDays);

    /** Withdraws the latest active consent for this principal/purpose, if any. Idempotent. */
    void withdrawConsent(String dataPrincipalId, String purpose);

    /** True if the latest consent record for this principal/purpose is granted and not expired. */
    boolean hasActiveConsent(String dataPrincipalId, String purpose);

    /** Full consent history for a data principal, across all purposes — useful for access requests. */
    List<ConsentRecord> getConsentHistory(String dataPrincipalId);

    /** Throws {@link ConsentNotGrantedException} if {@link #hasActiveConsent} is false. */
    void requireConsent(String dataPrincipalId, String purpose);
}
