package com.iot.gateway.protocol;

public interface ProtocolHandler {
    
    String getProtocolName();
    
    void handleMessage(String deviceId, Object message);
    
    Object parseMessage(byte[] data);
    
    byte[] encodeMessage(Object message);
    
    boolean validateMessage(Object message);
}
