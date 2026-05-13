package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.entity.InspectionTask;
import com.inspection.entity.RepairOrder;
import com.inspection.enums.TaskStatus;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        
        List<InspectionTask> tasks = DataStorage.TASK_MAP.values().stream().collect(Collectors.toList());
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long abnormalTasks = tasks.stream().filter(t -> Boolean.TRUE.equals(t.getHasAbnormal())).count();
        
        result.put("totalDevices", DataStorage.DEVICE_MAP.size());
        result.put("totalTasks", totalTasks);
        result.put("completedTasks", completedTasks);
        result.put("completionRate", totalTasks > 0 ? String.format("%.2f", (double) completedTasks / totalTasks * 100) : "0");
        result.put("abnormalRate", totalTasks > 0 ? String.format("%.2f", (double) abnormalTasks / totalTasks * 100) : "0");
        result.put("pendingRepairs", DataStorage.REPAIR_ORDER_MAP.size());
        
        return result;
    }

    public Map<String, Object> getDeviceHealthTrend() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> deviceNames = DataStorage.DEVICE_MAP.values().stream()
                .map(Device::getName)
                .collect(Collectors.toList());
        
        List<List<Integer>> healthData = DataStorage.DEVICE_MAP.values().stream()
                .map(Device::getHealthHistory)
                .collect(Collectors.toList());
        
        result.put("deviceNames", deviceNames);
        result.put("healthData", healthData);
        
        return result;
    }

    public Map<String, Object> getTaskStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Long> statusCount = DataStorage.TASK_MAP.values().stream()
                .collect(Collectors.groupingBy(t -> t.getStatus().getDescription(), Collectors.counting()));
        
        result.put("statusCount", statusCount);
        
        return result;
    }
}