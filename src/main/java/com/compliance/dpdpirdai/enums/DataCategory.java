package com.compliance.dpdpirdai.enums;

/**
 * Classifies a personal-data field for masking, encryption defaults, and RoPA-style
 * inventory reporting. Extend freely for domain-specific categories.
 */
public enum DataCategory {
    NAME,
    EMAIL,
    PHONE,
    ADDRESS,
    GOVERNMENT_ID,
    FINANCIAL,
    HEALTH,
    BIOMETRIC,
    POLICY_DATA,
    CLAIM_DATA,
    NOMINEE_DATA,
    BENEFICIARY_DATA,
    OTHER
}
