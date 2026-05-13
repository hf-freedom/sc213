package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionPlan;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InspectionPlanService {

    @Resource
    private DeviceService deviceService;

    public List<InspectionPlan> list() {
        return DataStorage.PLAN_MAP.values().stream().collect(Collectors.toList());
    }

    public InspectionPlan getById(String id) {
        return DataStorage.PLAN_MAP.get(id);
    }

    public InspectionPlan save(InspectionPlan plan) {
        if (plan.getId() == null) {
            plan.setId(UUID.randomUUID().toString());
            plan.setCreateTime(LocalDateTime.now());
        }
        plan.setUpdateTime(LocalDateTime.now());
        
        Device device = deviceService.getById(plan.getDeviceId());
        if (device != null) {
            plan.setDeviceName(device.getName());
        }
        
        DataStorage.PLAN_MAP.put(plan.getId(), plan);
        return plan;
    }

    public void delete(String id) {
        DataStorage.PLAN_MAP.remove(id);
    }

    public List<InspectionPlan> getEnabledPlans() {
        return DataStorage.PLAN_MAP.values().stream()
                .filter(p -> Boolean.TRUE.equals(p.getEnabled()))
                .collect(Collectors.toList());
    }
}