package com.iot.data.config;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApi;
import com.influxdb.client.QueryApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfluxDBConfig {
    
    @Value("${influxdb.url:http://localhost:8086}")
    private String url;
    
    @Value("${influxdb.token:my-super-secret-admin-token}")
    private String token;
    
    @Value("${influxdb.org:iot}")
    private String org;
    
    @Value("${influxdb.bucket:telemetry}")
    private String bucket;
    
    @Bean
    public InfluxDBClient influxDBClient() {
        return InfluxDBClientFactory.create(url, token.toCharArray(), org, bucket);
    }
    
    @Bean
    public WriteApi writeApi(InfluxDBClient influxDBClient) {
        return influxDBClient.getWriteApi();
    }
    
    @Bean
    public QueryApi queryApi(InfluxDBClient influxDBClient) {
        return influxDBClient.getQueryApi();
    }
    
    public String getBucket() {
        return bucket;
    }
    
    public String getOrg() {
        return org;
    }
}
