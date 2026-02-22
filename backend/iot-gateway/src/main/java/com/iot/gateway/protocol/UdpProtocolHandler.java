package com.iot.gateway.protocol;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.iot.common.constant.IotConstant;

import java.util.Map;

@Slf4j
@Component
public class UdpProtocolHandler implements ProtocolHandler {
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public String getProtocolName() {
        return "UDP";
    }
    
    @Override
    public void handleMessage(String deviceId, Object message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, json);
            log.info("UDP data from device {} sent to Kafka", deviceId);
        } catch (Exception e) {
            log.error("Failed to handle UDP message", e);
        }
    }
    
    @Override
    public Object parseMessage(byte[] data) {
        try {
            String json = new String(data);
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            log.error("Failed to parse UDP message", e);
            return null;
        }
    }
    
    @Override
    public byte[] encodeMessage(Object message) {
        try {
            return objectMapper.writeValueAsBytes(message);
        } catch (Exception e) {
            log.error("Failed to encode UDP message", e);
            return new byte[0];
        }
    }
    
    @Override
    public boolean validateMessage(Object message) {
        return message instanceof Map;
    }
}
