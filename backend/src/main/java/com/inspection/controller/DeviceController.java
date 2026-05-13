package com.inspection.controller;

import com.inspection.common.Result;
import com.inspection.entity.Device;
import com.inspection.enums.DeviceStatus;
import com.inspection.service.DeviceService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Resource
    private DeviceService deviceService;

    @GetMapping
    public Result<List<Device>> list() {
        return Result.success(deviceService.list());
    }

    @GetMapping("/{id}")
    public Result<Device> getById(@PathVariable String id) {
        return Result.success(deviceService.getById(id));
    }

    @PostMapping
    public Result<Device> save(@RequestBody Device device) {
        return Result.success(deviceService.save(device));
    }

    @PutMapping("/{id}")
    public Result<Device> update(@PathVariable String id, @RequestBody Device device) {
        device.setId(id);
        return Result.success(deviceService.save(device));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        deviceService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Device> updateStatus(@PathVariable String id, @RequestParam DeviceStatus status) {
        return Result.success(deviceService.updateStatus(id, status));
    }
}