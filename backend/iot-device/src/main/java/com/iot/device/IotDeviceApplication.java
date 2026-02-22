package com.iot.device;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.iot.device.mapper")
public class IotDeviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(IotDeviceApplication.class, args);
    }
}
