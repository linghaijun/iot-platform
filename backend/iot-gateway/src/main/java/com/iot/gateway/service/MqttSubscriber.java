package com.iot.gateway.service;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class MqttSubscriber implements CommandLineRunner {

    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private MqttConnectOptions mqttConnectOptions;

    @Autowired
    private MqttMessageHandler messageHandler;

    @Value("${mqtt.retry.max-attempts:10}")
    private int maxRetryAttempts;

    @Value("${mqtt.retry.delay-seconds:5}")
    private int retryDelaySeconds;

    private static final String TOPIC_TELEMETRY = "iot/+/telemetry";
    private static final String TOPIC_HEARTBEAT = "iot/+/heartbeat";
    private static final String TOPIC_EVENT = "iot/+/event";
    private static final String TOPIC_RESPONSE = "iot/+/response";

    @Override
    public void run(String... args) throws Exception {
        connectWithRetry();
    }

    private void connectWithRetry() {
        int attempt = 0;
        while (attempt < maxRetryAttempts) {
            attempt++;
            try {
                if (mqttClient.isConnected()) {
                    log.info("MQTT client already connected");
                    subscribeToTopics();
                    return;
                }

                mqttClient.connect(mqttConnectOptions);
                log.info("MQTT Gateway connected to broker: {}", mqttConnectOptions.getServerURIs()[0]);

                subscribeToTopics();

                log.info("MQTT Gateway successfully connected and subscribed to all topics");
                return;

            } catch (Exception e) {
                log.warn("MQTT connection attempt {}/{} failed: {}", attempt, maxRetryAttempts, e.getMessage());

                if (attempt < maxRetryAttempts) {
                    try {
                        log.info("Retrying in {} seconds...", retryDelaySeconds);
                        TimeUnit.SECONDS.sleep(retryDelaySeconds);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.error("Retry interrupted", ie);
                        break;
                    }
                } else {
                    log.error("Failed to connect to MQTT broker after {} attempts. Application will continue and rely on automatic reconnection.", maxRetryAttempts);
                }
            }
        }
    }

    private void subscribeToTopics() throws Exception {
        mqttClient.subscribe(TOPIC_TELEMETRY, new IMqttMessageListener() {
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String payload = new String(message.getPayload());
                log.debug("Received telemetry message on topic: {}", topic);
                messageHandler.handleTelemetryMessage(topic, payload);
            }
        });
        log.info("Subscribed to topic: {}", TOPIC_TELEMETRY);

        mqttClient.subscribe(TOPIC_HEARTBEAT, new IMqttMessageListener() {
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String payload = new String(message.getPayload());
                log.debug("Received heartbeat message on topic: {}", topic);
                messageHandler.handleHeartbeatMessage(topic, payload);
            }
        });
        log.info("Subscribed to topic: {}", TOPIC_HEARTBEAT);

        mqttClient.subscribe(TOPIC_EVENT, new IMqttMessageListener() {
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String payload = new String(message.getPayload());
                log.debug("Received event message on topic: {}", topic);
            }
        });
        log.info("Subscribed to topic: {}", TOPIC_EVENT);

        mqttClient.subscribe(TOPIC_RESPONSE, new IMqttMessageListener() {
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String payload = new String(message.getPayload());
                log.debug("Received command response on topic: {}", topic);
                messageHandler.handleCommandResponse(topic, payload);
            }
        });
        log.info("Subscribed to topic: {}", TOPIC_RESPONSE);
    }
}
