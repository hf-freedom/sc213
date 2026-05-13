package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionTask;
import com.inspection.entity.RepairOrder;
import com.inspection.enums.DeviceStatus;
import com.inspection.enums.RepairStatus;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RepairOrderService {

    @Resource
    private DeviceService deviceService;

    public List<RepairOrder> list() {
        return DataStorage.REPAIR_ORDER_MAP.values().stream().collect(Collectors.toList());
    }

    public RepairOrder getById(String id) {
        return DataStorage.REPAIR_ORDER_MAP.get(id);
    }

    public RepairOrder createRepairOrder(InspectionTask task, String abnormalDesc) {
        RepairOrder order = new RepairOrder();
        order.setId(UUID.randomUUID().toString());
        order.setTaskId(task.getId());
        order.setDeviceId(task.getDeviceId());
        order.setDeviceName(task.getDeviceName());
        order.setAbnormalDescription(abnormalDesc);
        order.setStatus(RepairStatus.PENDING);
        order.setCreateTime(LocalDateTime.now());
        DataStorage.REPAIR_ORDER_MAP.put(order.getId(), order);

        Device device = deviceService.getById(task.getDeviceId());
        if (device != null) {
            device.setStatus(DeviceStatus.REPAIRING);
        }

        return order;
    }

    public RepairOrder startRepair(String orderId, String repairer) {
        RepairOrder order = getById(orderId);
        if (order != null) {
            order.setStatus(RepairStatus.IN_PROGRESS);
            order.setRepairer(repairer);
            order.setStartTime(LocalDateTime.now());
        }
        return order;
    }

    public RepairOrder completeRepair(String orderId, String repairContent) {
        RepairOrder order = getById(orderId);
        if (order != null) {
            order.setStatus(RepairStatus.COMPLETED);
            order.setRepairContent(repairContent);
            order.setCompleteTime(LocalDateTime.now());

            Device device = deviceService.getById(order.getDeviceId());
            if (device != null) {
                device.setStatus(DeviceStatus.NORMAL);
                deviceService.updateHealthScore(order.getDeviceId(), 5);
            }
        }
        return order;
    }

    public List<RepairOrder> getOrdersByDevice(String deviceId) {
        return DataStorage.REPAIR_ORDER_MAP.values().stream()
                .filter(o -> o.getDeviceId().equals(deviceId))
                .collect(Collectors.toList());
    }

    public boolean hasActiveRepair(String deviceId) {
        return DataStorage.REPAIR_ORDER_MAP.values().stream()
                .anyMatch(o -> o.getDeviceId().equals(deviceId) && 
                        (o.getStatus() == RepairStatus.PENDING || o.getStatus() == RepairStatus.IN_PROGRESS));
    }
}