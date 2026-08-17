package com.compliance.dpdpirdai.consent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsentRepository extends JpaRepository<ConsentRecord, String> {

    List<ConsentRecord> findByDataPrincipalId(String dataPrincipalId);

    Optional<ConsentRecord> findTopByDataPrincipalIdAndPurposeOrderByConsentTimestampDesc(
            String dataPrincipalId, String purpose);
}
