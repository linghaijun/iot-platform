package com.iot.data.config;

import com.iot.common.constant.IotConstant;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Data
@Component
@ConfigurationProperties(prefix = "device.heartbeat")
public class DeviceHeartbeatProperties {
    
    private Duration timeout = Duration.ofSeconds(IotConstant.Device.DEFAULT_HEARTBEAT_TIMEOUT);
    
    private long checkIntervalMs = 30000;
    
    public long getTimeoutMillis() {
        return timeout.toMillis();
    }
}
