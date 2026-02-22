package com.iot.gateway.protocol;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.stereotype.Component;
import com.iot.common.constant.IotConstant;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSocketProtocolHandler implements ProtocolHandler {
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    @Override
    public String getProtocolName() {
        return "WebSocket";
    }
    
    @Override
    public void handleMessage(String deviceId, Object message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, json);
            log.info("WebSocket data from device {} sent to Kafka", deviceId);
        } catch (Exception e) {
            log.error("Failed to handle WebSocket message", e);
        }
    }
    
    @Override
    public Object parseMessage(byte[] data) {
        return parseMessage(new String(data));
    }
    
    public Object parseMessage(String data) {
        try {
            return objectMapper.readValue(data, Map.class);
        } catch (Exception e) {
            log.error("Failed to parse WebSocket message", e);
            return null;
        }
    }
    
    @Override
    public byte[] encodeMessage(Object message) {
        try {
            return objectMapper.writeValueAsBytes(message);
        } catch (Exception e) {
            log.error("Failed to encode WebSocket message", e);
            return new byte[0];
        }
    }
    
    @Override
    public boolean validateMessage(Object message) {
        return message instanceof Map;
    }
    
    public void addSession(String deviceId, WebSocketSession session) {
        sessions.put(deviceId, session);
    }
    
    public void removeSession(String deviceId) {
        sessions.remove(deviceId);
    }
    
    public void sendMessage(String deviceId, Object message) {
        WebSocketSession session = sessions.get(deviceId);
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
            } catch (Exception e) {
                log.error("Failed to send WebSocket message to device {}", deviceId, e);
            }
        }
    }
}
