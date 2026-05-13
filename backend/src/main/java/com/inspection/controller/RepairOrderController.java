package com.inspection.controller;

import com.inspection.common.Result;
import com.inspection.entity.RepairOrder;
import com.inspection.service.RepairOrderService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
public class RepairOrderController {

    @Resource
    private RepairOrderService repairOrderService;

    @GetMapping
    public Result<List<RepairOrder>> list() {
        return Result.success(repairOrderService.list());
    }

    @GetMapping("/{id}")
    public Result<RepairOrder> getById(@PathVariable String id) {
        return Result.success(repairOrderService.getById(id));
    }

    @PutMapping("/{id}/start")
    public Result<RepairOrder> startRepair(@PathVariable String id, @RequestBody Map<String, String> body) {
        return Result.success(repairOrderService.startRepair(id, body.get("repairer")));
    }

    @PutMapping("/{id}/complete")
    public Result<RepairOrder> completeRepair(@PathVariable String id, @RequestBody Map<String, String> body) {
        return Result.success(repairOrderService.completeRepair(id, body.get("repairContent")));
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<RepairOrder>> getOrdersByDevice(@PathVariable String deviceId) {
        return Result.success(repairOrderService.getOrdersByDevice(deviceId));
    }
}