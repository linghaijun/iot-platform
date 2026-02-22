package com.iot.gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class CommandDeliveryService {
    
    @Autowired
    private MqttClient mqttClient;
    
    @Autowired
    private MqttMessageHandler messageHandler;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, CommandContext> pendingCommands = new ConcurrentHashMap<>();
    
    public void sendCommand(String deviceId, String command, Map<String, Object> payload) {
        try {
            String topic = "iot/" + deviceId + "/command";
            
            Map<String, Object> commandData = new java.util.HashMap<>();
            commandData.put("command", command);
            commandData.put("payload", payload);
            commandData.put("timestamp", System.currentTimeMillis());
            commandData.put("messageId", generateMessageId());
            
            String message = objectMapper.writeValueAsString(commandData);
            
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(1);
            
            mqttClient.publish(topic, mqttMessage);
            
            String messageId = (String) commandData.get("messageId");
            pendingCommands.put(messageId, new CommandContext(deviceId, command, System.currentTimeMillis()));
            
            log.info("Command sent to device: {}, command: {}", deviceId, command);
            
        } catch (Exception e) {
            log.error("Failed to send command to device: {}", deviceId, e);
        }
    }
    
    public void handleCommandResponse(String deviceId, String messageId, Map<String, Object> response) {
        CommandContext context = pendingCommands.remove(messageId);
        if (context != null) {
            log.info("Command response received for messageId: {}, device: {}", messageId, deviceId);
        }
    }
    
    private String generateMessageId() {
        return "cmd_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
    }
    
    private static class CommandContext {
        private final String deviceId;
        private final String command;
        private final long sendTime;
        
        public CommandContext(String deviceId, String command, long sendTime) {
            this.deviceId = deviceId;
            this.command = command;
            this.sendTime = sendTime;
        }
        
        public String getDeviceId() { return deviceId; }
        public String getCommand() { return command; }
        public long getSendTime() { return sendTime; }
    }
}
