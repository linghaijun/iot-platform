package com.iot.gateway.config;

import com.iot.gateway.service.MqttSubscriber;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Slf4j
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
    
    // 使用 @Lazy 延迟注入，避免循环依赖
    // MqttConfig 创建 MqttClient，MqttSubscriber 依赖 MqttClient
    private static MqttSubscriber mqttSubscriber;
    
    @Autowired
    public void setMqttSubscriber(@Lazy MqttSubscriber mqttSubscriber) {
        MqttConfig.mqttSubscriber = mqttSubscriber;
    }
    
    private static final String[] TOPICS = {
        "iot/+/telemetry",
        "iot/+/heartbeat",
        "iot/+/event",
        "iot/+/response"
    };
    
    private static final int[] QOS = {1, 1, 1, 1};
    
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
        
        client.setCallback(new MqttCallbackExtended() {
            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                if (reconnect) {
                    log.info("MQTT reconnected to broker: {}", serverURI);
                    // 调用 MqttSubscriber 的重连订阅方法，确保带消息监听器
                    if (mqttSubscriber != null) {
                        mqttSubscriber.resubscribeOnReconnect();
                    } else {
                        log.warn("MqttSubscriber not available, attempting basic re-subscription without message listeners");
                        try {
                            client.subscribe(TOPICS, QOS);
                            log.info("Re-subscribed to all topics after reconnection (without message listeners)");
                        } catch (MqttException e) {
                            log.error("Failed to re-subscribe to topics after reconnection", e);
                        }
                    }
                } else {
                    log.info("MQTT connected to broker: {}", serverURI);
                }
            }
            
            @Override
            public void connectionLost(Throwable cause) {
                log.warn("MQTT connection lost: {}. Automatic reconnection will be attempted...", cause.getMessage());
            }
            
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                log.debug("Message received on topic: {}", topic);
            }
            
            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                log.debug("Message delivered");
            }
        });
        
        return client;
    }
}
