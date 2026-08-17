package com.compliance.dpdpirdai.rights;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DataPrincipalRightsServiceImpl implements DataPrincipalRightsService {

    private final List<ErasureHandler> handlers;

    public DataPrincipalRightsServiceImpl(List<ErasureHandler> handlers) {
        this.handlers = new ArrayList<>(handlers);
    }

    @Override
    public Map<String, Object> handleAccessRequest(String dataPrincipalId) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (ErasureHandler handler : handlers) {
            result.put(handler.getHandlerName(), handler.exportFor(dataPrincipalId));
        }
        return result;
    }

    @Override
    public Map<String, Integer> handleErasureRequest(String dataPrincipalId) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (ErasureHandler handler : handlers) {
            result.put(handler.getHandlerName(), handler.eraseFor(dataPrincipalId));
        }
        return result;
    }

    @Override
    public void registerHandler(ErasureHandler handler) {
        handlers.add(handler);
    }
}
