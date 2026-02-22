package com.iot.simulator.client;

import com.iot.simulator.dto.RealDeviceDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class DeviceServiceClient {
    
    @Value("${device-service.url:http://localhost:8082}")
    private String deviceServiceUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public List<RealDeviceDTO> getAllDevices() {
        try {
            String url = deviceServiceUrl + "/api/v1/devices/list";
            ResponseEntity<ApiResponse<List<RealDeviceDTO>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<RealDeviceDTO>>>() {}
            );
            
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Failed to fetch devices from device service", e);
            return Collections.emptyList();
        }
    }
    
    public RealDeviceDTO getDeviceById(Long id) {
        try {
            String url = deviceServiceUrl + "/api/v1/devices/" + id;
            ResponseEntity<ApiResponse<RealDeviceDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<RealDeviceDTO>>() {}
            );
            
            if (response.getBody() != null) {
                return response.getBody().getData();
            }
            return null;
        } catch (Exception e) {
            log.error("Failed to fetch device by id: {}", id, e);
            return null;
        }
    }
    
    public List<RealDeviceDTO> getDevicesByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return ids.stream()
                .map(this::getDeviceById)
                .filter(java.util.Objects::nonNull)
                .toList();
    }
    
    @lombok.Data
    public static class ApiResponse<T> {
        private Integer code;
        private String message;
        private T data;
    }
}
