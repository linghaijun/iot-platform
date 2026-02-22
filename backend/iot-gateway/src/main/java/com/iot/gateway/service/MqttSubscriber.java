package com.iot.gateway.service;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MqttSubscriber implements CommandLineRunner {

    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private MqttConnectOptions mqttConnectOptions;

    @Autowired
    private MqttMessageHandler messageHandler;

    private static final String TOPIC_TELEMETRY = "iot/+/telemetry";
    private static final String TOPIC_HEARTBEAT = "iot/+/heartbeat";
    private static final String TOPIC_EVENT = "iot/+/event";
    private static final String TOPIC_RESPONSE = "iot/+/response";

    @Override
    public void run(String... args) throws Exception {
        try {
            mqttClient.connect(mqttConnectOptions);
            log.info("MQTT Gateway connected to broker: {}", mqttConnectOptions.getServerURIs()[0]);

            // 订阅遥测数据主题
            mqttClient.subscribe(TOPIC_TELEMETRY, new IMqttMessageListener() {
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());
                    log.debug("Received telemetry message on topic: {}", topic);
                    messageHandler.handleTelemetryMessage(topic, payload);
                }
            });
            log.info("Subscribed to topic: {}", TOPIC_TELEMETRY);

            // 订阅心跳主题
            mqttClient.subscribe(TOPIC_HEARTBEAT, new IMqttMessageListener() {
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());
                    log.debug("Received heartbeat message on topic: {}", topic);
                    messageHandler.handleHeartbeatMessage(topic, payload);
                }
            });
            log.info("Subscribed to topic: {}", TOPIC_HEARTBEAT);

            // 订阅事件主题
            mqttClient.subscribe(TOPIC_EVENT, new IMqttMessageListener() {
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());
                    log.debug("Received event message on topic: {}", topic);
                    // 可以扩展处理事件消息
                }
            });
            log.info("Subscribed to topic: {}", TOPIC_EVENT);

            // 订阅命令响应主题
            mqttClient.subscribe(TOPIC_RESPONSE, new IMqttMessageListener() {
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());
                    log.debug("Received command response on topic: {}", topic);
                    messageHandler.handleCommandResponse(topic, payload);
                }
            });
            log.info("Subscribed to topic: {}", TOPIC_RESPONSE);

            log.info("MQTT Gateway successfully connected and subscribed to all topics");

        } catch (Exception e) {
            log.error("Failed to connect to MQTT broker or subscribe to topics", e);
            throw e;
        }
    }
}
