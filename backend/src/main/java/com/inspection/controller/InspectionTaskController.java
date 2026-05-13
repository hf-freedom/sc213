package com.inspection.controller;

import com.inspection.common.Result;
import com.inspection.entity.InspectionTask;
import com.inspection.service.InspectionTaskService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class InspectionTaskController {

    @Resource
    private InspectionTaskService taskService;

    @GetMapping
    public Result<List<InspectionTask>> list() {
        return Result.success(taskService.list());
    }

    @GetMapping("/{id}")
    public Result<InspectionTask> getById(@PathVariable String id) {
        return Result.success(taskService.getById(id));
    }

    @PostMapping("/{id}/verify-qr")
    public Result<InspectionTask> verifyQR(@PathVariable String id, @RequestBody Map<String, String> body) {
        return Result.success(taskService.verifyQR(id, body.get("qrCode")));
    }

    @PostMapping("/{id}/submit")
    public Result<InspectionTask> submitResult(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            String result = (String) body.get("result");
            Boolean hasAbnormal = (Boolean) body.get("hasAbnormal");
            String abnormalDesc = (String) body.get("abnormalDescription");
            return Result.success(taskService.submitResult(id, result, hasAbnormal, abnormalDesc));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<InspectionTask>> getTasksByDevice(@PathVariable String deviceId) {
        return Result.success(taskService.getTasksByDevice(deviceId));
    }

    @PostMapping("/generate-daily")
    public Result<Integer> generateDailyTasks() {
        return Result.success(taskService.generateDailyTasks());
    }
}