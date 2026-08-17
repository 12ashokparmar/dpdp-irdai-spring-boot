package com.compliance.dpdpirdai.consent;

/**
 * Thrown when a method annotated {@code @RequiresConsent}, or an explicit call to
 * {@code ConsentService.requireConsent(...)}, finds no active consent for the given
 * data principal and purpose.
 */
public class ConsentNotGrantedException extends RuntimeException {

    private final String dataPrincipalId;
    private final String purpose;

    public ConsentNotGrantedException(String dataPrincipalId, String purpose) {
        super("No active consent found for data principal '" + dataPrincipalId
                + "' and purpose '" + purpose + "'");
        this.dataPrincipalId = dataPrincipalId;
        this.purpose = purpose;
    }

    public String getDataPrincipalId() {
        return dataPrincipalId;
    }

    public String getPurpose() {
        return purpose;
    }
}
