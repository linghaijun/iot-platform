package com.iot.device.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.exception.BusinessException;
import com.iot.common.constant.IotConstant;
import com.iot.device.dto.DeviceLocationDTO;
import com.iot.device.dto.DevicePositionDTO;
import com.iot.device.dto.DeviceStatisticsDTO;
import com.iot.device.dto.HouseViewDeviceDTO;
import com.iot.device.dto.RegionStatisticsDTO;
import com.iot.device.entity.Device;
import com.iot.device.entity.DeviceGroup;
import com.iot.device.entity.DevicePoint;
import com.iot.device.entity.DeviceTypePoint;
import com.iot.device.mapper.DeviceMapper;
import com.iot.device.entity.DeviceType;
import com.iot.device.service.DeviceGroupService;
import com.iot.device.service.DevicePointService;
import com.iot.device.service.DeviceService;
import com.iot.device.service.DeviceTypePointService;
import com.iot.device.service.DeviceTypeService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final DeviceGroupService deviceGroupService;
    private final DeviceTypePointService deviceTypePointService;
    private final DevicePointService devicePointService;
    private final DeviceTypeService deviceTypeService;

    public DeviceServiceImpl(DeviceGroupService deviceGroupService,
                            DeviceTypePointService deviceTypePointService,
                            DevicePointService devicePointService,
                            DeviceTypeService deviceTypeService) {
        this.deviceGroupService = deviceGroupService;
        this.deviceTypePointService = deviceTypePointService;
        this.devicePointService = devicePointService;
        this.deviceTypeService = deviceTypeService;
    }

    @Override
    public IPage<Device> pageDevice(int pageNum, int pageSize, String deviceName, String deviceCode, String status, Long groupId) {
        Page<Device> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(deviceName), Device::getDeviceName, deviceName)
               .like(StringUtils.hasText(deviceCode), Device::getDeviceCode, deviceCode)
               .eq(StringUtils.hasText(status), Device::getStatus, status)
               .eq(groupId != null, Device::getGroupId, groupId)
               .orderByDesc(Device::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public Device getByDeviceCode(String deviceCode) {
        return getOne(new LambdaQueryWrapper<Device>().eq(Device::getDeviceCode, deviceCode));
    }

    @Override
    public Device getByApiKey(String apiKey) {
        return getOne(new LambdaQueryWrapper<Device>().eq(Device::getApiKey, apiKey));
    }

    @Override
    public Device getByMqttUsername(String mqttUsername) {
        return getOne(new LambdaQueryWrapper<Device>().eq(Device::getMqttUsername, mqttUsername));
    }

    @Override
    @Transactional
    public boolean createDevice(Device device) {
        Device existing = getByDeviceCode(device.getDeviceCode());
        if (existing != null) {
            throw new BusinessException("设备编码已存在");
        }
        if (StringUtils.hasText(device.getSerialNumber())) {
            Device bySerial = getOne(new LambdaQueryWrapper<Device>().eq(Device::getSerialNumber, device.getSerialNumber()));
            if (bySerial != null) {
                throw new BusinessException("序列号已存在");
            }
        }
        device.setApiKey(generateApiKey());
        if (StringUtils.hasText(device.getMqttPassword())) {
            device.setMqttPassword(passwordEncoder.encode(device.getMqttPassword()));
        }
        device.setStatus(IotConstant.Device.STATUS_OFFLINE);
        boolean saved = save(device);

        if (saved && device.getDeviceTypeId() != null) {
            copyTypePointsToDevice(device.getId(), device.getDeviceTypeId());
        }

        return saved;
    }

    private void copyTypePointsToDevice(Long deviceId, Long deviceTypeId) {
        List<DeviceTypePoint> typePoints = deviceTypePointService.listByDeviceTypeId(deviceTypeId);
        for (DeviceTypePoint typePoint : typePoints) {
            DevicePoint devicePoint = new DevicePoint();
            devicePoint.setDeviceId(deviceId);
            devicePoint.setPointIdentifier(typePoint.getPointIdentifier());
            devicePoint.setPointName(typePoint.getPointName());
            devicePoint.setDataType(typePoint.getDataType());
            devicePoint.setUnit(typePoint.getUnit());
            devicePoint.setAccessMode(typePoint.getAccessMode());
            devicePoint.setCustomValue(typePoint.getDefaultValue());
            devicePoint.setDescription(typePoint.getDescription());
            devicePointService.save(devicePoint);
        }
    }

    @Override
    public boolean updateDevice(Device device) {
        Device existing = getById(device.getId());
        if (existing == null) {
            throw new BusinessException("设备不存在");
        }
        if (!existing.getDeviceCode().equals(device.getDeviceCode())) {
            Device duplicate = getByDeviceCode(device.getDeviceCode());
            if (duplicate != null) {
                throw new BusinessException("设备编码已存在");
            }
        }
        if (StringUtils.hasText(device.getMqttPassword()) && !device.getMqttPassword().startsWith("$2a$")) {
            device.setMqttPassword(passwordEncoder.encode(device.getMqttPassword()));
        } else {
            device.setMqttPassword(existing.getMqttPassword());
        }
        return updateById(device);
    }

    @Override
    public boolean deleteDevice(Long id) {
        Device device = getById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        return removeById(id);
    }

    @Override
    public boolean updateDeviceStatus(Long id, String status) {
        Device device = new Device();
        device.setId(id);
        device.setStatus(status);
        return updateById(device);
    }

    @Override
    public boolean updateLastSeenTime(Long id, LocalDateTime lastSeenTime) {
        Device device = new Device();
        device.setId(id);
        device.setLastSeenTime(lastSeenTime);
        device.setStatus(IotConstant.Device.STATUS_ONLINE);
        return updateById(device);
    }

    @Override
    public boolean validateApiKey(String deviceCode, String apiKey) {
        Device device = getByDeviceCode(deviceCode);
        if (device == null) {
            return false;
        }
        return device.getApiKey().equals(apiKey);
    }

    private String generateApiKey() {
        return "iot_" + IdUtil.fastSimpleUUID();
    }

    @Override
    public DeviceStatisticsDTO getDeviceStatistics() {
        DeviceStatisticsDTO dto = new DeviceStatisticsDTO();

        long total = count();
        long online = count(new LambdaQueryWrapper<Device>().eq(Device::getStatus, IotConstant.Device.STATUS_ONLINE));
        long offline = count(new LambdaQueryWrapper<Device>().eq(Device::getStatus, IotConstant.Device.STATUS_OFFLINE));
        long alert = count(new LambdaQueryWrapper<Device>().eq(Device::getStatus, IotConstant.Device.STATUS_ALERT));

        dto.setTotal(total);
        dto.setOnline(online);
        dto.setOffline(offline);
        dto.setAlert(alert);

        dto.setTotalChange("+0%");
        dto.setOnlineChange("+0%");
        dto.setOfflineChange("-0%");
        dto.setAlertChange("-0%");

        return dto;
    }

    @Override
    public List<DeviceLocationDTO> getDeviceLocations() {
        List<Device> devices = list();
        List<DeviceLocationDTO> locations = new ArrayList<>();

        int row = 0;
        for (Device device : devices) {
            DeviceLocationDTO dto = new DeviceLocationDTO();
            dto.setId(device.getId());
            dto.setName(device.getDeviceName());
            dto.setStatus(device.getStatus());
            dto.setX(15 + (row % 5) * 17);
            dto.setY(20 + (row / 5) * 20);
            locations.add(dto);
            row++;
        }

        return locations;
    }

    @Override
    public List<RegionStatisticsDTO> getRegionStatistics() {
        List<Device> devices = list();

        Map<Long, Long> groupCountMap = devices.stream()
                .filter(d -> d.getGroupId() != null)
                .collect(Collectors.groupingBy(Device::getGroupId, Collectors.counting()));

        long ungroupedCount = devices.stream()
                .filter(d -> d.getGroupId() == null)
                .count();

        List<RegionStatisticsDTO> result = new ArrayList<>();

        for (Map.Entry<Long, Long> entry : groupCountMap.entrySet()) {
            DeviceGroup group = deviceGroupService.getById(entry.getKey());
            if (group != null) {
                RegionStatisticsDTO dto = new RegionStatisticsDTO();
                dto.setName(group.getGroupName());
                dto.setCount(entry.getValue());
                dto.setPercent((int) ((entry.getValue() * 100) / devices.size()));
                result.add(dto);
            }
        }

        if (ungroupedCount > 0) {
            RegionStatisticsDTO dto = new RegionStatisticsDTO();
            dto.setName("未分组");
            dto.setCount(ungroupedCount);
            dto.setPercent((int) ((ungroupedCount * 100) / devices.size()));
            result.add(dto);
        }

        result.sort((a, b) -> Long.compare(b.getCount(), a.getCount()));

        return result.size() > 4 ? result.subList(0, 4) : result;
    }

    @Override
    public boolean updateDevicePosition(Long id, DevicePositionDTO position) {
        Device device = getById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        Device updateDevice = new Device();
        updateDevice.setId(id);
        updateDevice.setPositionX(position.getPositionX());
        updateDevice.setPositionY(position.getPositionY());
        updateDevice.setPositionZ(position.getPositionZ());
        return updateById(updateDevice);
    }

    @Override
    public boolean updateHouseDisplay(Long id, Boolean showInHouse) {
        Device device = getById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        Device updateDevice = new Device();
        updateDevice.setId(id);
        updateDevice.setShowInHouse(showInHouse);
        return updateById(updateDevice);
    }

    @Override
    public List<HouseViewDeviceDTO> getHouseViewDevices() {
        List<Device> devices = list(new LambdaQueryWrapper<Device>()
                .isNotNull(Device::getPositionX)
                .ne(Device::getShowInHouse, false)
                .orderByDesc(Device::getId));
        
        List<HouseViewDeviceDTO> result = new ArrayList<>();
        
        for (Device device : devices) {
            HouseViewDeviceDTO dto = new HouseViewDeviceDTO();
            dto.setId(device.getId());
            dto.setDeviceName(device.getDeviceName());
            dto.setDeviceCode(device.getDeviceCode());
            dto.setStatus(device.getStatus());
            dto.setDeviceTypeId(device.getDeviceTypeId());
            
            if (device.getDeviceTypeId() != null) {
                DeviceType deviceType = deviceTypeService.getById(device.getDeviceTypeId());
                if (deviceType != null) {
                    dto.setTypeCode(deviceType.getTypeCode());
                }
            }
            
            dto.setPositionX(device.getPositionX());
            dto.setPositionY(device.getPositionY());
            dto.setPositionZ(device.getPositionZ());
            dto.setShowInHouse(device.getShowInHouse());
            
            List<DevicePoint> points = devicePointService.listByDeviceId(device.getId());
            List<HouseViewDeviceDTO.PointWithDataDTO> pointDTOs = new ArrayList<>();
            
            for (DevicePoint point : points) {
                if (Boolean.TRUE.equals(point.getShowInHouse()) || point.getShowInHouse() == null) {
                    HouseViewDeviceDTO.PointWithDataDTO pointDTO = new HouseViewDeviceDTO.PointWithDataDTO();
                    pointDTO.setId(point.getId());
                    pointDTO.setPointIdentifier(point.getPointIdentifier());
                    pointDTO.setPointName(point.getPointName());
                    pointDTO.setDataType(point.getDataType());
                    pointDTO.setPrecision(point.getPrecision());
                    pointDTO.setUnit(point.getUnit());
                    pointDTO.setShowInHouse(point.getShowInHouse());
                    pointDTO.setDisplayOrder(point.getDisplayOrder());
                    pointDTOs.add(pointDTO);
                }
            }
            
            pointDTOs.sort((a, b) -> {
                if (a.getDisplayOrder() == null) return 1;
                if (b.getDisplayOrder() == null) return -1;
                return a.getDisplayOrder().compareTo(b.getDisplayOrder());
            });
            
            dto.setPoints(pointDTOs);
            result.add(dto);
        }
        
        return result;
    }
}
