package com.inspection.config;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionPlan;
import com.inspection.service.DeviceService;
import com.inspection.service.InspectionPlanService;
import com.inspection.service.InspectionTaskService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Resource
    private DeviceService deviceService;

    @Resource
    private InspectionPlanService planService;

    @Resource
    private InspectionTaskService taskService;

    @Override
    public void run(String... args) {
        Device device1 = new Device();
        device1.setName("数控机床-001");
        device1.setCode("CNC-001");
        device1.setLocation("A车间-1号");
        device1.setInspector("张三");
        deviceService.save(device1);

        Device device2 = new Device();
        device2.setName("工业机器人-001");
        device2.setCode("ROBOT-001");
        device2.setLocation("A车间-2号");
        device2.setInspector("李四");
        deviceService.save(device2);

        Device device3 = new Device();
        device3.setName("传送带-001");
        device3.setCode("CONV-001");
        device3.setLocation("B车间-1号");
        device3.setInspector("王五");
        deviceService.save(device3);

        InspectionPlan plan1 = new InspectionPlan();
        plan1.setDeviceId(device1.getId());
        plan1.setCycleType("DAILY");
        plan1.setCycleValue(1);
        plan1.setScheduledTime(LocalTime.of(8, 0));
        plan1.setInspector("张三");
        plan1.setEnabled(true);
        planService.save(plan1);

        InspectionPlan plan2 = new InspectionPlan();
        plan2.setDeviceId(device2.getId());
        plan2.setCycleType("DAILY");
        plan2.setCycleValue(1);
        plan2.setScheduledTime(LocalTime.of(8, 30));
        plan2.setInspector("李四");
        plan2.setEnabled(true);
        planService.save(plan2);

        InspectionPlan plan3 = new InspectionPlan();
        plan3.setDeviceId(device3.getId());
        plan3.setCycleType("DAILY");
        plan3.setCycleValue(1);
        plan3.setScheduledTime(LocalTime.of(9, 0));
        plan3.setInspector("王五");
        plan3.setEnabled(true);
        planService.save(plan3);

        taskService.createTask(plan1, device1);
        taskService.createTask(plan2, device2);
        taskService.createTask(plan3, device3);
    }
}