package com.iot.data.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceStatusKafkaConsumer {

    private final DeviceOnlineStatusService deviceOnlineStatusService;
    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = IotConstant.Kafka.TOPIC_DEVICE_STATUS,
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeDeviceStatus(List<ConsumerRecord<String, String>> records) {
        for (ConsumerRecord<String, String> record : records) {
            try {
                Map<String, Object> statusMessage = objectMapper.readValue(record.value(), Map.class);
                
                Long deviceId = ((Number) statusMessage.get("deviceId")).longValue();
                String status = (String) statusMessage.get("status");
                String reason = (String) statusMessage.get("reason");
                
                log.debug("Received device status from Kafka: deviceId={}, status={}, reason={}", deviceId, status, reason);
                
                if ("online".equals(status)) {
                    if ("heartbeat".equals(reason)) {
                        if (deviceOnlineStatusService.isOnline(deviceId)) {
                            deviceOnlineStatusService.updateHeartbeat(deviceId);
                        } else {
                            deviceOnlineStatusService.setOnline(deviceId);
                        }
                    } else {
                        deviceOnlineStatusService.setOnline(deviceId);
                    }
                    
                    deviceService.updateDeviceStatus(deviceId, IotConstant.Device.STATUS_ONLINE);
                    deviceService.updateLastSeenTime(deviceId);
                } else if ("offline".equals(status)) {
                    deviceOnlineStatusService.setOffline(deviceId, reason);
                    deviceService.updateDeviceStatus(deviceId, IotConstant.Device.STATUS_OFFLINE);
                }
                
            } catch (Exception e) {
                log.error("Failed to process device status message: {}", record.value(), e);
            }
        }
    }
}
