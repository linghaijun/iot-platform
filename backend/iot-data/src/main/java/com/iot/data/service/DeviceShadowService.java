package com.iot.data.service;

import java.util.List;
import java.util.Map;

public interface DeviceShadowService {

    Map<String, Object> getDeviceShadow(Long deviceId);

    Map<Long, Map<String, Object>> getDeviceShadowBatch(List<Long> deviceIds);

    boolean updateDeviceShadow(Long deviceId, Map<String, Object> shadowData);

    boolean clearDeviceShadow(Long deviceId);
}
