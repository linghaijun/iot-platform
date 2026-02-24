package com.iot.device.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.device.entity.DeviceTypePoint;
import com.iot.device.service.DeviceTypePointService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DeviceTypePointControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DeviceTypePointService deviceTypePointService;

    @InjectMocks
    private DeviceTypePointController controller;

    private ObjectMapper objectMapper;

    private DeviceTypePoint createTestPoint(Long id, Long deviceTypeId, String identifier) {
        DeviceTypePoint point = new DeviceTypePoint();
        point.setId(id);
        point.setDeviceTypeId(deviceTypeId);
        point.setPointName("测试测点-" + identifier);
        point.setPointIdentifier(identifier);
        point.setDataType(IotConstant.Point.DATA_TYPE_FLOAT);
        point.setUnit("℃");
        point.setAccessMode(IotConstant.Point.ACCESS_READ);
        return point;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void listByDeviceType_shouldReturnPoints() throws Exception {
        Long deviceTypeId = 1L;
        List<DeviceTypePoint> points = List.of(
                createTestPoint(1L, deviceTypeId, "temp"),
                createTestPoint(2L, deviceTypeId, "humidity")
        );
        when(deviceTypePointService.listByDeviceTypeId(deviceTypeId)).thenReturn(points);

        mockMvc.perform(get("/api/v1/device-type-points/device-type/{deviceTypeId}", deviceTypeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].pointIdentifier").value("temp"));
    }

    @Test
    void listByDeviceType_shouldReturnEmptyList() throws Exception {
        when(deviceTypePointService.listByDeviceTypeId(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/device-type-points/device-type/{deviceTypeId}", 999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void get_shouldReturnPoint() throws Exception {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        when(deviceTypePointService.getById(1L)).thenReturn(point);

        mockMvc.perform(get("/api/v1/device-type-points/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.pointIdentifier").value("temp"));
    }

    @Test
    void get_shouldReturnErrorWhenNotFound() throws Exception {
        when(deviceTypePointService.getById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/v1/device-type-points/{id}", 999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void create_shouldSucceed() throws Exception {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        when(deviceTypePointService.createDeviceTypePoint(any(DeviceTypePoint.class))).thenReturn(true);

        mockMvc.perform(post("/api/v1/device-type-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(point)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void create_shouldReturnErrorOnFailure() throws Exception {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        when(deviceTypePointService.createDeviceTypePoint(any(DeviceTypePoint.class))).thenReturn(false);

        mockMvc.perform(post("/api/v1/device-type-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(point)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void update_shouldSucceed() throws Exception {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        when(deviceTypePointService.updateDeviceTypePoint(any(DeviceTypePoint.class))).thenReturn(true);

        mockMvc.perform(put("/api/v1/device-type-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(point)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void update_shouldReturnErrorOnFailure() throws Exception {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        when(deviceTypePointService.updateDeviceTypePoint(any(DeviceTypePoint.class))).thenReturn(false);

        mockMvc.perform(put("/api/v1/device-type-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(point)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void delete_shouldSucceed() throws Exception {
        when(deviceTypePointService.deleteDeviceTypePoint(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/device-type-points/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void delete_shouldReturnErrorOnFailure() throws Exception {
        when(deviceTypePointService.deleteDeviceTypePoint(999L)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/device-type-points/{id}", 999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
