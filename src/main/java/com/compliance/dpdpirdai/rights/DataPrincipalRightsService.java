package com.compliance.dpdpirdai.rights;

import java.util.Map;

/**
 * Fan-out entry point for DPDP data-principal rights requests. Delegates to every
 * registered {@link ErasureHandler} bean, so you only maintain the per-domain logic —
 * not the request-handling plumbing.
 */
public interface DataPrincipalRightsService {

    /** Access request: returns one export per registered handler, keyed by handler name. */
    Map<String, Object> handleAccessRequest(String dataPrincipalId);

    /** Erasure request: runs every registered handler and returns records-affected per handler. */
    Map<String, Integer> handleErasureRequest(String dataPrincipalId);

    /** Programmatic registration, in addition to auto-detected Spring beans. */
    void registerHandler(ErasureHandler handler);
}
