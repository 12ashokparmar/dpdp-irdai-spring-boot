package com.compliance.dpdpirdai.breach;

import java.time.Instant;
import java.util.List;

public class BreachDetails {

    private final String breachId;
    private final Instant detectedAt;
    private final String description;
    private final List<String> affectedDataPrincipalIds;
    private final String natureOfData;
    private final String rootCause;

    public BreachDetails(String breachId, Instant detectedAt, String description,
                          List<String> affectedDataPrincipalIds, String natureOfData, String rootCause) {
        this.breachId = breachId;
        this.detectedAt = detectedAt;
        this.description = description;
        this.affectedDataPrincipalIds = affectedDataPrincipalIds;
        this.natureOfData = natureOfData;
        this.rootCause = rootCause;
    }

    public String getBreachId() {
        return breachId;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getAffectedDataPrincipalIds() {
        return affectedDataPrincipalIds;
    }

    public String getNatureOfData() {
        return natureOfData;
    }

    public String getRootCause() {
        return rootCause;
    }
}
