package com.inspection.task;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionPlan;
import com.inspection.enums.DeviceStatus;
import com.inspection.service.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;

@Component
public class ScheduledTasks {

    @Resource
    private InspectionPlanService planService;

    @Resource
    private InspectionTaskService taskService;

    @Resource
    private DeviceService deviceService;

    @Resource
    private RepairOrderService repairOrderService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void generateDailyTasks() {
        List<InspectionPlan> plans = planService.getEnabledPlans();
        for (InspectionPlan plan : plans) {
            Device device = deviceService.getById(plan.getDeviceId());
            if (device != null && device.getStatus() != DeviceStatus.REPAIRING 
                    && device.getStatus() != DeviceStatus.DISABLED) {
                if (!repairOrderService.hasActiveRepair(device.getId())) {
                    taskService.createTask(plan, device);
                }
            }
        }
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void checkOverdueTasks() {
        taskService.checkOverdueTasks();
    }
}