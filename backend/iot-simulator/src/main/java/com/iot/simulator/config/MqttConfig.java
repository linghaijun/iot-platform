package com.iot.simulator.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqttConfig {
    
    @Value("${simulator.mqtt.broker:tcp://localhost:1883}")
    private String broker;
    
    @Value("${simulator.mqtt.username:}")
    private String username;
    
    @Value("${simulator.mqtt.password:}")
    private String password;
    
    @Value("${simulator.mqtt.client-id:iot-simulator}")
    private String clientId;
    
    @Value("${simulator.mqtt.timeout:30}")
    private int timeout;
    
    @Value("${simulator.mqtt.keepalive:60}")
    private int keepalive;
    
    @Bean
    @ConditionalOnProperty(name = "simulator.mock-mode", havingValue = "false")
    public MqttConnectOptions mqttConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{broker});
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setCleanSession(true);
        options.setConnectionTimeout(timeout);
        options.setKeepAliveInterval(keepalive);
        options.setAutomaticReconnect(true);
        options.setMaxInflight(1000);
        return options;
    }
    
    @Bean
    @ConditionalOnProperty(name = "simulator.mock-mode", havingValue = "false")
    public MqttClient mqttClient() throws MqttException {
        MqttClient client = new MqttClient(broker, clientId + "_" + System.currentTimeMillis(), null);
        return client;
    }
}
