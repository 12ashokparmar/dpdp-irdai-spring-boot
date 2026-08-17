package com.compliance.dpdpirdai.retention;

/**
 * Indicative minimum retention periods, drawn from the IRDAI (Minimum Information
 * Required for Investigation and Inspection) Regulations, 2020 (10-year minimum from
 * the date of the last transaction, for insurers/intermediaries/insurance
 * intermediaries) and common company records-preservation policies filed under the
 * IRDAI (Maintenance of Insurance Records) Regulations, 2015.
 *
 * <p><b>These are engineering defaults, not legal advice.</b> Actual minimums vary by
 * document type and by each insurer's board-approved preservation policy. Confirm exact
 * periods with your compliance/legal team and override per-category where needed —
 * this enum exists so retention logic has a sane starting point instead of a magic number
 * buried in a service class.
 */
public enum IrdaiRetentionCategory {

    POLICY_DOCUMENT(10, "Min. 10 years from date of last transaction - IRDAI (Minimum Information Required "
            + "for Investigation and Inspection) Regulations, 2020"),
    CLAIM_RECORD(10, "Min. 10 years from date of last transaction / claim settlement"),
    KYC_RECORD(10, "Min. 10 years, aligned with PMLA and IRDAI record-keeping norms"),
    PROPOSAL_FORM(10, "Min. 10 years from date of last transaction"),
    AGENT_INTERMEDIARY_RECORD(10, "Min. 10 years from date of last transaction"),
    BOARD_MINUTES(8, "Commonly preserved not less than 8 years per company archival policy"),
    GENERAL_CORRESPONDENCE(5, "Commonly preserved 5 years absent a longer statutory requirement");

    private final int minimumYears;
    private final String basis;

    IrdaiRetentionCategory(int minimumYears, String basis) {
        this.minimumYears = minimumYears;
        this.basis = basis;
    }

    public int getMinimumYears() {
        return minimumYears;
    }

    public String getBasis() {
        return basis;
    }
}
