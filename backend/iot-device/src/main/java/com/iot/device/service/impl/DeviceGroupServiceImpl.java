package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.exception.BusinessException;
import com.iot.device.entity.DeviceGroup;
import com.iot.device.entity.Device;
import com.iot.device.mapper.DeviceGroupMapper;
import com.iot.device.mapper.DeviceMapper;
import com.iot.device.service.DeviceGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceGroupServiceImpl extends ServiceImpl<DeviceGroupMapper, DeviceGroup> implements DeviceGroupService {
    
    @Autowired
    private DeviceMapper deviceMapper;
    
    @Override
    public IPage<DeviceGroup> pageDeviceGroup(int pageNum, int pageSize, String groupName) {
        Page<DeviceGroup> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(groupName), DeviceGroup::getGroupName, groupName)
               .orderByAsc(DeviceGroup::getSortOrder)
               .orderByDesc(DeviceGroup::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public List<DeviceGroup> listByParentId(Long parentId) {
        return list(new LambdaQueryWrapper<DeviceGroup>()
                .eq(DeviceGroup::getParentId, parentId)
                .orderByAsc(DeviceGroup::getSortOrder));
    }
    
    @Override
    public List<DeviceGroup> tree() {
        List<DeviceGroup> allGroups = list();
        return buildTree(0L, allGroups);
    }
    
    private List<DeviceGroup> buildTree(Long parentId, List<DeviceGroup> allGroups) {
        return allGroups.stream()
                .filter(g -> (parentId == null && g.getParentId() == null) || 
                            (parentId != null && parentId.equals(g.getParentId())))
                .peek(g -> g.setChildren(buildTree(g.getId(), allGroups)))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean createDeviceGroup(DeviceGroup deviceGroup) {
        return save(deviceGroup);
    }
    
    @Override
    public boolean updateDeviceGroup(DeviceGroup deviceGroup) {
        DeviceGroup existing = getById(deviceGroup.getId());
        if (existing == null) {
            throw new BusinessException("分组不存在");
        }
        return updateById(deviceGroup);
    }
    
    @Override
    public boolean deleteDeviceGroup(Long id) {
        long childCount = count(new LambdaQueryWrapper<DeviceGroup>().eq(DeviceGroup::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该分组下存在子分组，无法删除");
        }
        long deviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>().eq(Device::getGroupId, id));
        if (deviceCount > 0) {
            throw new BusinessException("该分组下存在设备，无法删除");
        }
        return removeById(id);
    }
}
