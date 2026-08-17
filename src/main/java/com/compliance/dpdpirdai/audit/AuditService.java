package com.compliance.dpdpirdai.audit;

public interface AuditService {

    /**
     * Records one audit event. {@code performedBy} may be null; the default implementation
     * stores "SYSTEM" in that case — wire it to your security context if you need the actor's
     * identity (e.g. wrap this bean and pull it from Spring Security's Authentication).
     */
    void log(String action, String dataPrincipalId, String performedBy, String arguments, boolean success, String failureReason);
}
