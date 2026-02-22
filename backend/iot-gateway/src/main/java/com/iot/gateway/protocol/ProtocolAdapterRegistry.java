package com.iot.gateway.protocol;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProtocolAdapterRegistry {
    
    private final Map<String, ProtocolHandler> handlers = new HashMap<>();
    
    public void registerHandler(ProtocolHandler handler) {
        handlers.put(handler.getProtocolName(), handler);
        System.out.println("Registered protocol handler: " + handler.getProtocolName());
    }
    
    public ProtocolHandler getHandler(String protocolName) {
        return handlers.get(protocolName);
    }
    
    public boolean hasHandler(String protocolName) {
        return handlers.containsKey(protocolName);
    }
    
    public List<String> getSupportedProtocols() {
        return List.copyOf(handlers.keySet());
    }
}
