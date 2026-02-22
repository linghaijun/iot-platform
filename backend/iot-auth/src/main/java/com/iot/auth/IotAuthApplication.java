package com.iot.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.iot.auth.mapper")
public class IotAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(IotAuthApplication.class, args);
    }
}
