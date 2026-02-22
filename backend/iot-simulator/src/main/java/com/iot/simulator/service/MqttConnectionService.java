package com.iot.simulator.service;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MqttConnectionService implements CommandLineRunner {

    @Autowired
    private MqttClient mqttClient;

    @Autowired
    private MqttConnectOptions mqttConnectOptions;

    @Value("${simulator.mock-mode:false}")
    private boolean mockMode;

    @Override
    public void run(String... args) throws Exception {
        if (mockMode) {
            log.info("Mock mode is enabled, skipping MQTT connection");
            return;
        }

        try {
            if (mqttClient != null && !mqttClient.isConnected()) {
                mqttClient.connect(mqttConnectOptions);
                log.info("MQTT Simulator connected to broker: {}", mqttConnectOptions.getServerURIs()[0]);
            }
        } catch (Exception e) {
            log.error("Failed to connect to MQTT broker", e);
            throw e;
        }
    }
}
