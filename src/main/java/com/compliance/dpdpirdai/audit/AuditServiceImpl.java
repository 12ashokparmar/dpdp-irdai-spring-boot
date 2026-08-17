package com.compliance.dpdpirdai.audit;

import java.time.Instant;

public class AuditServiceImpl implements AuditService {

    private final AuditEventRepository auditEventRepository;

    public AuditServiceImpl(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Override
    public void log(String action, String dataPrincipalId, String performedBy, String arguments,
                     boolean success, String failureReason) {
        AuditEvent event = new AuditEvent(
                action,
                dataPrincipalId,
                performedBy != null ? performedBy : "SYSTEM",
                Instant.now(),
                arguments,
                success ? "SUCCESS" : "FAILURE",
                failureReason);
        auditEventRepository.save(event);
    }
}
