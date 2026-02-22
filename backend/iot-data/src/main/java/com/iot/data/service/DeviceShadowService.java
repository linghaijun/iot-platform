package com.iot.data.service;

import java.util.Map;

public interface DeviceShadowService {

    Map<String, Object> getDeviceShadow(Long deviceId);

    boolean updateDeviceShadow(Long deviceId, Map<String, Object> shadowData);

    boolean clearDeviceShadow(Long deviceId);
}
