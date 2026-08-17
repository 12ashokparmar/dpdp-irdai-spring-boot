package com.compliance.dpdpirdai.retention;

import java.time.LocalDate;

public final class RetentionEnforcer {

    private RetentionEnforcer() {
    }

    public static boolean isEligibleForDisposal(LocalDate lastTransactionDate, IrdaiRetentionCategory category) {
        return disposalEligibleDate(lastTransactionDate, category).isBefore(LocalDate.now());
    }

    public static LocalDate disposalEligibleDate(LocalDate lastTransactionDate, IrdaiRetentionCategory category) {
        return lastTransactionDate.plusYears(category.getMinimumYears());
    }
}
