package com.iot.gateway.config;

import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqttConfig {
    
    @Value("${mqtt.broker:tcp://localhost:1883}")
    private String broker;
    
    @Value("${mqtt.username:}")
    private String username;
    
    @Value("${mqtt.password:}")
    private String password;
    
    @Value("${mqtt.client-id:iot-gateway}")
    private String clientId;
    
    @Value("${mqtt.timeout:30}")
    private int timeout;
    
    @Value("${mqtt.keepalive:60}")
    private int keepalive;
    
    @Bean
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
    public MqttClient mqttClient() throws MqttException {
        MqttClient client = new MqttClient(broker, clientId + "_" + System.currentTimeMillis(), null);
        client.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
                System.out.println("MQTT connection lost: " + cause.getMessage());
            }
            
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                System.out.println("Message received on topic: " + topic);
            }
            
            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                System.out.println("Message delivered");
            }
        });
        return client;
    }
}
