package com.iot.data.scheduler;

import com.iot.common.constant.IotConstant;
import com.iot.data.config.DeviceHeartbeatProperties;
import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceOnlineStatusSchedulerTest {

    @Mock
    private DeviceOnlineStatusService deviceOnlineStatusService;

    @Mock
    private DeviceService deviceService;

    @Mock
    private DeviceHeartbeatProperties heartbeatProperties;

    @InjectMocks
    private DeviceOnlineStatusScheduler scheduler;

    private static final Long DEVICE_ID_1 = 1L;
    private static final Long DEVICE_ID_2 = 2L;
    private static final Long DEVICE_ID_3 = 3L;
    private static final long TIMEOUT_MILLIS = 60000L;

    @BeforeEach
    void setUp() {
        lenient().when(heartbeatProperties.getTimeoutMillis()).thenReturn(TIMEOUT_MILLIS);
    }

    @Test
    void checkDeviceOnlineStatus_shouldSkipWhenLockNotAcquired() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(false);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).getOnlineDeviceIds();
        verify(deviceOnlineStatusService, never()).releaseLock();
    }

    @Test
    void checkDeviceOnlineStatus_shouldReleaseLockAfterCheck() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService).releaseLock();
    }

    @Test
    void checkDeviceOnlineStatus_shouldReleaseLockEvenOnException() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenThrow(new RuntimeException("Redis error"));

        assertThrows(RuntimeException.class, () -> scheduler.checkDeviceOnlineStatus());

        verify(deviceOnlineStatusService).releaseLock();
    }

    @Test
    void checkDeviceOnlineStatus_shouldNotMarkOfflineWhenHeartbeatRecent() {
        long now = System.currentTimeMillis();
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(List.of(DEVICE_ID_1));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(now);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).setOffline(anyLong(), anyString());
        verify(deviceService, never()).updateDeviceStatus(anyLong(), anyString());
    }

    @Test
    void checkDeviceOnlineStatus_shouldMarkOfflineWhenHeartbeatTimeout() {
        long oldHeartbeat = System.currentTimeMillis() - TIMEOUT_MILLIS - 1000;
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(List.of(DEVICE_ID_1));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(oldHeartbeat);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService).setOffline(DEVICE_ID_1, "timeout");
        verify(deviceService).updateDeviceStatus(DEVICE_ID_1, IotConstant.Device.STATUS_OFFLINE);
    }

    @Test
    void checkDeviceOnlineStatus_shouldHandleMultipleDevices() {
        long now = System.currentTimeMillis();
        long oldHeartbeat = now - TIMEOUT_MILLIS - 1000;

        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds())
                .thenReturn(Arrays.asList(DEVICE_ID_1, DEVICE_ID_2, DEVICE_ID_3));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(now);
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_2)).thenReturn(oldHeartbeat);
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_3)).thenReturn(oldHeartbeat);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).setOffline(eq(DEVICE_ID_1), anyString());
        verify(deviceOnlineStatusService).setOffline(DEVICE_ID_2, "timeout");
        verify(deviceOnlineStatusService).setOffline(DEVICE_ID_3, "timeout");
        verify(deviceService, times(2)).updateDeviceStatus(anyLong(), eq(IotConstant.Device.STATUS_OFFLINE));
    }

    @Test
    void checkDeviceOnlineStatus_shouldHandleNullHeartbeat() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(List.of(DEVICE_ID_1));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(null);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).setOffline(anyLong(), anyString());
    }

    @Test
    void checkDeviceOnlineStatus_shouldHandleEmptyOnlineDevicesList() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).getLastHeartbeat(anyLong());
        verify(deviceOnlineStatusService, never()).setOffline(anyLong(), anyString());
    }

    @Test
    void checkDeviceOnlineStatus_shouldContinueOnIndividualDeviceError() {
        long oldHeartbeat = System.currentTimeMillis() - TIMEOUT_MILLIS - 1000;

        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds())
                .thenReturn(Arrays.asList(DEVICE_ID_1, DEVICE_ID_2));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(oldHeartbeat);
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_2)).thenReturn(oldHeartbeat);
        doThrow(new RuntimeException("Redis error")).when(deviceOnlineStatusService)
                .setOffline(DEVICE_ID_1, "timeout");

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService).setOffline(DEVICE_ID_2, "timeout");
        verify(deviceService).updateDeviceStatus(DEVICE_ID_2, IotConstant.Device.STATUS_OFFLINE);
    }

    @Test
    void checkDeviceOnlineStatus_shouldUseConfiguredTimeout() {
        long customTimeout = 120000L;
        when(heartbeatProperties.getTimeoutMillis()).thenReturn(customTimeout);
        long heartbeatTime = System.currentTimeMillis() - 90000L;

        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(List.of(DEVICE_ID_1));
        when(deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID_1)).thenReturn(heartbeatTime);

        scheduler.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, never()).setOffline(anyLong(), anyString());
    }
}
