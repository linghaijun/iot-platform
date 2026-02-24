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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DistributedLockBehaviorTest {

    @Mock
    private DeviceOnlineStatusService deviceOnlineStatusService;

    @Mock
    private DeviceService deviceService;

    @Mock
    private DeviceHeartbeatProperties heartbeatProperties;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private DeviceOnlineStatusScheduler scheduler1;

    @InjectMocks
    private DeviceOnlineStatusScheduler scheduler2;

    private static final long TIMEOUT_MILLIS = 60000L;

    @BeforeEach
    void setUp() {
        when(heartbeatProperties.getTimeoutMillis()).thenReturn(TIMEOUT_MILLIS);
    }

    @Test
    void onlyOneSchedulerShouldExecuteWhenLockIsAcquired() throws Exception {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true, false);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        CountDownLatch latch = new CountDownLatch(2);
        AtomicInteger executionCount = new AtomicInteger(0);

        doAnswer(invocation -> {
            executionCount.incrementAndGet();
            latch.countDown();
            return null;
        }).when(deviceOnlineStatusService).releaseLock();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            scheduler1.checkDeviceOnlineStatus();
            latch.countDown();
        });

        executor.submit(() -> {
            scheduler2.checkDeviceOnlineStatus();
            latch.countDown();
        });

        boolean completed = latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(completed);
        verify(deviceOnlineStatusService, times(1)).getOnlineDeviceIds();
        verify(deviceOnlineStatusService, times(1)).releaseLock();
    }

    @Test
    void lockAcquisitionShouldBeAtomic() throws InterruptedException {
        AtomicInteger successfulAcquisitions = new AtomicInteger(0);
        AtomicInteger totalAttempts = new AtomicInteger(0);

        when(deviceOnlineStatusService.acquireLock()).thenAnswer(invocation -> {
            totalAttempts.incrementAndGet();
            return successfulAcquisitions.incrementAndGet() == 1;
        });
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            DeviceOnlineStatusScheduler scheduler = new DeviceOnlineStatusScheduler(
                    deviceOnlineStatusService, deviceService, heartbeatProperties);

            executor.submit(() -> {
                try {
                    startLatch.await();
                    scheduler.checkDeviceOnlineStatus();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        endLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(threadCount, totalAttempts.get());
        verify(deviceOnlineStatusService, times(1)).getOnlineDeviceIds();
    }

    @Test
    void lockShouldBeReleasedEvenOnException() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenThrow(new RuntimeException("Redis connection failed"));

        assertThrows(RuntimeException.class, () -> scheduler1.checkDeviceOnlineStatus());

        verify(deviceOnlineStatusService).releaseLock();
    }

    @Test
    void lockShouldBeReleasedBeforeNextAttempt() {
        when(deviceOnlineStatusService.acquireLock()).thenReturn(true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        scheduler1.checkDeviceOnlineStatus();
        scheduler1.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, times(2)).acquireLock();
        verify(deviceOnlineStatusService, times(2)).releaseLock();
    }

    @Test
    void concurrentSchedulersShouldNotInterfere() throws Exception {
        AtomicInteger instance1Executions = new AtomicInteger(0);
        AtomicInteger instance2Executions = new AtomicInteger(0);
        AtomicInteger lockContention = new AtomicInteger(0);

        when(deviceOnlineStatusService.acquireLock()).thenAnswer(invocation -> {
            int contention = lockContention.incrementAndGet();
            if (contention == 1) {
                return true;
            }
            return false;
        });

        doAnswer(invocation -> {
            lockContention.decrementAndGet();
            return null;
        }).when(deviceOnlineStatusService).releaseLock();

        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenAnswer(invocation -> {
            Thread.sleep(50);
            return Collections.emptyList();
        });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(20);

        for (int i = 0; i < 10; i++) {
            executor.submit(() -> {
                scheduler1.checkDeviceOnlineStatus();
                instance1Executions.incrementAndGet();
                latch.countDown();
            });
            executor.submit(() -> {
                scheduler2.checkDeviceOnlineStatus();
                instance2Executions.incrementAndGet();
                latch.countDown();
            });
        }

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(completed);
        verify(deviceOnlineStatusService, atLeast(1)).getOnlineDeviceIds();
    }

    @Test
    void schedulerShouldHandleLockTimeout() {
        when(deviceOnlineStatusService.acquireLock())
                .thenReturn(false, false, true);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenReturn(Collections.emptyList());

        scheduler1.checkDeviceOnlineStatus();
        scheduler1.checkDeviceOnlineStatus();
        scheduler1.checkDeviceOnlineStatus();

        verify(deviceOnlineStatusService, times(3)).acquireLock();
        verify(deviceOnlineStatusService, times(1)).getOnlineDeviceIds();
        verify(deviceOnlineStatusService, times(1)).releaseLock();
    }

    @Test
    void multipleSchedulersWithStaggeredTiming() throws Exception {
        AtomicInteger lockState = new AtomicInteger(0);
        AtomicInteger maxConcurrent = new AtomicInteger(0);

        when(deviceOnlineStatusService.acquireLock()).thenAnswer(invocation -> {
            return lockState.compareAndSet(0, 1);
        });

        doAnswer(invocation -> {
            lockState.set(0);
            return null;
        }).when(deviceOnlineStatusService).releaseLock();

        AtomicInteger runningCount = new AtomicInteger(0);
        when(deviceOnlineStatusService.getOnlineDeviceIds()).thenAnswer(invocation -> {
            int current = runningCount.incrementAndGet();
            maxConcurrent.set(Math.max(maxConcurrent.get(), current));
            Thread.sleep(100);
            runningCount.decrementAndGet();
            return Collections.emptyList();
        });

        ExecutorService executor = Executors.newFixedThreadPool(5);
        CountDownLatch latch = new CountDownLatch(5);

        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                scheduler1.checkDeviceOnlineStatus();
                latch.countDown();
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(1, maxConcurrent.get(), "Only one scheduler should execute at a time");
    }
}
