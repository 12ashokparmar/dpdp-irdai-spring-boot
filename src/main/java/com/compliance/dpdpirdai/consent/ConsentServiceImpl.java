package com.compliance.dpdpirdai.consent;

import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class ConsentServiceImpl implements ConsentService {

    private final ConsentRepository consentRepository;

    public ConsentServiceImpl(ConsentRepository consentRepository) {
        this.consentRepository = consentRepository;
    }

    @Override
    @Transactional
    public ConsentRecord recordConsent(String dataPrincipalId, String purpose, String consentArtifactVersion, Integer validForDays) {
        Instant now = Instant.now();
        Instant expiresAt = validForDays != null ? now.plus(validForDays, ChronoUnit.DAYS) : null;
        ConsentRecord record = new ConsentRecord(dataPrincipalId, purpose, true, now, expiresAt, consentArtifactVersion);
        return consentRepository.save(record);
    }

    @Override
    @Transactional
    public void withdrawConsent(String dataPrincipalId, String purpose) {
        consentRepository.findTopByDataPrincipalIdAndPurposeOrderByConsentTimestampDesc(dataPrincipalId, purpose)
                .filter(ConsentRecord::isConsentGiven)
                .ifPresent(record -> {
                    record.setConsentGiven(false);
                    record.setWithdrawnTimestamp(Instant.now());
                    consentRepository.save(record);
                });
    }

    @Override
    public boolean hasActiveConsent(String dataPrincipalId, String purpose) {
        Optional<ConsentRecord> latest = consentRepository
                .findTopByDataPrincipalIdAndPurposeOrderByConsentTimestampDesc(dataPrincipalId, purpose);
        if (latest.isEmpty()) {
            return false;
        }
        ConsentRecord record = latest.get();
        if (!record.isConsentGiven()) {
            return false;
        }
        return record.getExpiresAt() == null || record.getExpiresAt().isAfter(Instant.now());
    }

    @Override
    public List<ConsentRecord> getConsentHistory(String dataPrincipalId) {
        return consentRepository.findByDataPrincipalId(dataPrincipalId);
    }

    @Override
    public void requireConsent(String dataPrincipalId, String purpose) {
        if (!hasActiveConsent(dataPrincipalId, purpose)) {
            throw new ConsentNotGrantedException(dataPrincipalId, purpose);
        }
    }
}
