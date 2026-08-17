package com.compliance.dpdpirdai.rights;

/**
 * Implement one of these per data domain that holds personal data (customer profile,
 * policy/KYC records, claim documents, ...) and register it as a Spring bean — it is
 * auto-collected by {@code DataPrincipalRightsService}.
 *
 * <pre>{@code
 * @Component
 * class PolicyholderErasureHandler implements ErasureHandler {
 *     public String getHandlerName() { return "POLICYHOLDER_KYC"; }
 *     public int eraseFor(String dataPrincipalId) { ... anonymize/delete rows ... }
 *     public Object exportFor(String dataPrincipalId) { ... return a redacted snapshot ... }
 * }
 * }</pre>
 */
public interface ErasureHandler {

    /** Unique label for this data domain, e.g. "CUSTOMER_PROFILE", "POLICY_KYC", "CLAIM_DOCUMENTS". */
    String getHandlerName();

    /**
     * Erase or anonymize all personal data held for this data principal in this domain.
     * Prefer anonymization over hard delete where you have an independent statutory
     * retention obligation (e.g. IRDAI record-keeping) that outlives the DPDP erasure request —
     * see {@code IrdaiRetentionCategory} for indicative minimums.
     *
     * @return number of records affected
     */
    int eraseFor(String dataPrincipalId);

    /** Return a serializable snapshot of personal data held for this principal, for an access request. */
    Object exportFor(String dataPrincipalId);
}
