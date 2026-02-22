package com.iot.data.service;

import java.util.Map;

public interface DeviceService {

    Long getDeviceIdByCode(String deviceCode);

    Map<String, Long> getDeviceIdMapByCodes(java.util.List<String> deviceCodes);
}
