package com.iot.gateway;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"com.iot.gateway", "com.iot.device"})
@MapperScan({"com.iot.device.mapper", "com.iot.data.mapper"})
public class IotGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(IotGatewayApplication.class, args);
    }
}
