package com.compliance.dpdpirdai.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, String> {

    List<AuditEvent> findByDataPrincipalId(String dataPrincipalId);
}
