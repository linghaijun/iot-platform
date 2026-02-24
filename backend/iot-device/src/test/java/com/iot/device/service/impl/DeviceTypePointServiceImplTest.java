package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.constant.IotConstant;
import com.iot.common.exception.BusinessException;
import com.iot.device.entity.DeviceTypePoint;
import com.iot.device.mapper.DeviceTypePointMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceTypePointServiceImplTest {

    @Mock
    private DeviceTypePointMapper deviceTypePointMapper;

    @InjectMocks
    private DeviceTypePointServiceImpl service;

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

    @Test
    void listByDeviceTypeId_shouldReturnPoints() {
        Long deviceTypeId = 1L;
        List<DeviceTypePoint> expectedPoints = List.of(
                createTestPoint(1L, deviceTypeId, "temp"),
                createTestPoint(2L, deviceTypeId, "humidity")
        );
        when(deviceTypePointMapper.selectByDeviceTypeId(deviceTypeId)).thenReturn(expectedPoints);

        List<DeviceTypePoint> result = service.listByDeviceTypeId(deviceTypeId);

        assertEquals(2, result.size());
        verify(deviceTypePointMapper).selectByDeviceTypeId(deviceTypeId);
    }

    @Test
    void listByDeviceTypeId_shouldReturnEmptyListWhenNull() {
        List<DeviceTypePoint> result = service.listByDeviceTypeId(null);

        assertTrue(result.isEmpty());
        verify(deviceTypePointMapper, never()).selectByDeviceTypeId(any());
    }

    @Test
    void pageDeviceTypePoint_shouldReturnPagedResults() {
        Page<DeviceTypePoint> page = new Page<>(1, 10);
        page.setRecords(List.of(createTestPoint(1L, 1L, "temp")));
        page.setTotal(1);
        when(deviceTypePointMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        IPage<DeviceTypePoint> result = service.pageDeviceTypePoint(1, 10, 1L, null);

        assertEquals(1, result.getRecords().size());
        assertEquals(1, result.getTotal());
    }

    @Test
    void pageDeviceTypePoint_shouldFilterByPointName() {
        Page<DeviceTypePoint> page = new Page<>(1, 10);
        page.setRecords(List.of(createTestPoint(1L, 1L, "temp")));
        when(deviceTypePointMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        IPage<DeviceTypePoint> result = service.pageDeviceTypePoint(1, 10, 1L, "温度");

        assertEquals(1, result.getRecords().size());
    }

    @Test
    void getById_shouldReturnPoint() {
        DeviceTypePoint expected = createTestPoint(1L, 1L, "temp");
        when(deviceTypePointMapper.selectById(1L)).thenReturn(expected);

        DeviceTypePoint result = service.getById(1L);

        assertNotNull(result);
        assertEquals("temp", result.getPointIdentifier());
    }

    @Test
    void getById_shouldReturnNullWhenNotFound() {
        when(deviceTypePointMapper.selectById(999L)).thenReturn(null);

        DeviceTypePoint result = service.getById(999L);

        assertNull(result);
    }

    @Test
    void createDeviceTypePoint_shouldSucceed() {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        when(deviceTypePointMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(deviceTypePointMapper.insert(point)).thenReturn(1);

        boolean result = service.createDeviceTypePoint(point);

        assertTrue(result);
        verify(deviceTypePointMapper).insert(point);
    }

    @Test
    void createDeviceTypePoint_shouldThrowWhenInvalidDataType() {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        point.setDataType("invalid_type");

        assertThrows(BusinessException.class, () -> service.createDeviceTypePoint(point));
    }

    @Test
    void createDeviceTypePoint_shouldThrowWhenDuplicateIdentifier() {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        when(deviceTypePointMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BusinessException.class, () -> service.createDeviceTypePoint(point));
    }

    @Test
    void createDeviceTypePoint_shouldSetDefaultAccessMode() {
        DeviceTypePoint point = createTestPoint(null, 1L, "temp");
        point.setAccessMode("invalid");
        when(deviceTypePointMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(deviceTypePointMapper.insert(point)).thenReturn(1);

        service.createDeviceTypePoint(point);

        assertEquals(IotConstant.Point.ACCESS_READ, point.getAccessMode());
    }

    @Test
    void updateDeviceTypePoint_shouldSucceed() {
        DeviceTypePoint existing = createTestPoint(1L, 1L, "temp");
        DeviceTypePoint update = createTestPoint(1L, 1L, "temp");
        update.setPointName("更新后的名称");
        when(deviceTypePointMapper.selectById(1L)).thenReturn(existing);
        when(deviceTypePointMapper.updateById(update)).thenReturn(1);

        boolean result = service.updateDeviceTypePoint(update);

        assertTrue(result);
    }

    @Test
    void updateDeviceTypePoint_shouldThrowWhenNotFound() {
        DeviceTypePoint update = createTestPoint(999L, 1L, "temp");
        when(deviceTypePointMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> service.updateDeviceTypePoint(update));
    }

    @Test
    void updateDeviceTypePoint_shouldThrowWhenInvalidDataType() {
        DeviceTypePoint existing = createTestPoint(1L, 1L, "temp");
        DeviceTypePoint update = createTestPoint(1L, 1L, "temp");
        update.setDataType("invalid_type");
        when(deviceTypePointMapper.selectById(1L)).thenReturn(existing);

        assertThrows(BusinessException.class, () -> service.updateDeviceTypePoint(update));
    }

    @Test
    void deleteDeviceTypePoint_shouldSucceed() {
        DeviceTypePoint existing = createTestPoint(1L, 1L, "temp");
        when(deviceTypePointMapper.selectById(1L)).thenReturn(existing);
        when(deviceTypePointMapper.deleteById(1L)).thenReturn(1);

        boolean result = service.deleteDeviceTypePoint(1L);

        assertTrue(result);
    }

    @Test
    void deleteDeviceTypePoint_shouldThrowWhenNotFound() {
        when(deviceTypePointMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> service.deleteDeviceTypePoint(999L));
    }

    @Test
    void validateDataType_shouldReturnTrueForValidInteger() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setDataType(IotConstant.Point.DATA_TYPE_INTEGER);

        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_INTEGER, "123"));
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_INTEGER, 123));
    }

    @Test
    void validateDataType_shouldReturnFalseForInvalidInteger() {
        assertFalse(service.validateDataType(IotConstant.Point.DATA_TYPE_INTEGER, "abc"));
    }

    @Test
    void validateDataType_shouldReturnTrueForValidFloat() {
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_FLOAT, "12.34"));
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_FLOAT, 12.34));
    }

    @Test
    void validateDataType_shouldReturnFalseForInvalidFloat() {
        assertFalse(service.validateDataType(IotConstant.Point.DATA_TYPE_FLOAT, "abc"));
    }

    @Test
    void validateDataType_shouldReturnTrueForValidBoolean() {
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_BOOLEAN, "true"));
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_BOOLEAN, "false"));
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_BOOLEAN, true));
    }

    @Test
    void validateDataType_shouldReturnTrueForString() {
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_STRING, "any string"));
    }

    @Test
    void validateDataType_shouldReturnTrueForNullValue() {
        assertTrue(service.validateDataType(IotConstant.Point.DATA_TYPE_INTEGER, null));
    }

    @Test
    void validateDataType_shouldReturnFalseForUnknownType() {
        assertFalse(service.validateDataType("unknown", "value"));
    }

    @Test
    void hasReadAccess_shouldReturnTrueForReadMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_READ);

        assertTrue(service.hasReadAccess(point));
    }

    @Test
    void hasReadAccess_shouldReturnTrueForReadWriteMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_READ_WRITE);

        assertTrue(service.hasReadAccess(point));
    }

    @Test
    void hasReadAccess_shouldReturnFalseForWriteOnlyMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_WRITE);

        assertFalse(service.hasReadAccess(point));
    }

    @Test
    void hasWriteAccess_shouldReturnTrueForWriteMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_WRITE);

        assertTrue(service.hasWriteAccess(point));
    }

    @Test
    void hasWriteAccess_shouldReturnTrueForReadWriteMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_READ_WRITE);

        assertTrue(service.hasWriteAccess(point));
    }

    @Test
    void hasWriteAccess_shouldReturnFalseForReadOnlyMode() {
        DeviceTypePoint point = createTestPoint(1L, 1L, "temp");
        point.setAccessMode(IotConstant.Point.ACCESS_READ);

        assertFalse(service.hasWriteAccess(point));
    }
}
