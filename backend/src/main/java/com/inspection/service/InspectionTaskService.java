package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionPlan;
import com.inspection.entity.InspectionTask;
import com.inspection.entity.RepairOrder;
import com.inspection.enums.DeviceStatus;
import com.inspection.enums.RepairStatus;
import com.inspection.enums.TaskStatus;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InspectionTaskService {

    @Resource
    private DeviceService deviceService;

    @Resource
    private RepairOrderService repairOrderService;

    public List<InspectionTask> list() {
        return DataStorage.TASK_MAP.values().stream().collect(Collectors.toList());
    }

    public InspectionTask getById(String id) {
        return DataStorage.TASK_MAP.get(id);
    }

    public InspectionTask createTask(InspectionPlan plan, Device device) {
        InspectionTask task = new InspectionTask();
        task.setId(UUID.randomUUID().toString());
        task.setPlanId(plan.getId());
        task.setDeviceId(device.getId());
        task.setDeviceName(device.getName());
        task.setDeviceCode(device.getCode());
        task.setDeviceLocation(device.getLocation());
        task.setInspector(plan.getInspector());
        task.setStatus(TaskStatus.PENDING);
        task.setScheduledTime(LocalDateTime.now());
        task.setQrCode(UUID.randomUUID().toString());
        task.setQrVerified(false);
        task.setHasAbnormal(false);
        task.setCreateTime(LocalDateTime.now());
        DataStorage.TASK_MAP.put(task.getId(), task);
        return task;
    }

    public InspectionTask verifyQR(String taskId, String qrCode) {
        InspectionTask task = getById(taskId);
        if (task != null && task.getQrCode().equals(qrCode)) {
            task.setQrVerified(true);
            task.setStatus(TaskStatus.IN_PROGRESS);
            task.setActualStartTime(LocalDateTime.now());
        }
        return task;
    }

    public InspectionTask submitResult(String taskId, String result, Boolean hasAbnormal, String abnormalDesc) {
        InspectionTask task = getById(taskId);
        if (task == null) {
            return null;
        }
        if (!Boolean.TRUE.equals(task.getQrVerified())) {
            throw new RuntimeException("请先扫码验证");
        }

        task.setInspectionResult(result);
        task.setHasAbnormal(hasAbnormal);
        task.setAbnormalDescription(abnormalDesc);
        task.setStatus(TaskStatus.COMPLETED);
        task.setActualEndTime(LocalDateTime.now());

        Device device = deviceService.getById(task.getDeviceId());
        if (device != null) {
            device.setLastInspectionTime(LocalDateTime.now());
            
            if (Boolean.TRUE.equals(hasAbnormal)) {
                device.setStatus(DeviceStatus.ABNORMAL);
                deviceService.updateHealthScore(task.getDeviceId(), -10);
                repairOrderService.createRepairOrder(task, abnormalDesc);
            } else {
                if (device.getStatus() == DeviceStatus.ABNORMAL) {
                    device.setStatus(DeviceStatus.NORMAL);
                }
                deviceService.updateHealthScore(task.getDeviceId(), 2);
            }
        }

        return task;
    }

    public void checkOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        for (InspectionTask task : DataStorage.TASK_MAP.values()) {
            if (task.getStatus() == TaskStatus.PENDING || task.getStatus() == TaskStatus.IN_PROGRESS) {
                if (task.getScheduledTime().plusHours(24).isBefore(now)) {
                    task.setStatus(TaskStatus.OVERDUE);
                }
            }
        }
    }

    public List<InspectionTask> getTasksByDevice(String deviceId) {
        return DataStorage.TASK_MAP.values().stream()
                .filter(t -> t.getDeviceId().equals(deviceId))
                .collect(Collectors.toList());
    }

    public int generateDailyTasks() {
        List<InspectionPlan> enabledPlans = DataStorage.PLAN_MAP.values().stream()
                .filter(p -> Boolean.TRUE.equals(p.getEnabled()))
                .collect(Collectors.toList());
        
        int count = 0;
        for (InspectionPlan plan : enabledPlans) {
            Device device = DataStorage.DEVICE_MAP.get(plan.getDeviceId());
            if (device != null && device.getStatus() != DeviceStatus.REPAIRING 
                    && device.getStatus() != DeviceStatus.DISABLED) {
                boolean hasActiveRepair = DataStorage.REPAIR_ORDER_MAP.values().stream()
                        .anyMatch(o -> o.getDeviceId().equals(device.getId()) && 
                                (o.getStatus() == RepairStatus.PENDING || o.getStatus() == RepairStatus.IN_PROGRESS));
                if (!hasActiveRepair) {
                    createTask(plan, device);
                    count++;
                }
            }
        }
        return count;
    }
}