package com.inspection.service;

import com.inspection.entity.Device;
import com.inspection.enums.DeviceStatus;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    public List<Device> list() {
        return DataStorage.DEVICE_MAP.values().stream().collect(Collectors.toList());
    }

    public Device getById(String id) {
        return DataStorage.DEVICE_MAP.get(id);
    }

    public Device save(Device device) {
        if (device.getId() == null) {
            device.setId(UUID.randomUUID().toString());
        }
        DataStorage.DEVICE_MAP.put(device.getId(), device);
        return device;
    }

    public void delete(String id) {
        DataStorage.DEVICE_MAP.remove(id);
    }

    public Device updateStatus(String id, DeviceStatus status) {
        Device device = getById(id);
        if (device != null) {
            device.setStatus(status);
        }
        return device;
    }

    public void updateHealthScore(String deviceId, int scoreChange) {
        Device device = getById(deviceId);
        if (device != null) {
            int newScore = Math.max(0, Math.min(100, device.getHealthScore() + scoreChange));
            device.setHealthScore(newScore);
            device.getHealthHistory().add(newScore);
            if (device.getHealthHistory().size() > 30) {
                device.getHealthHistory().remove(0);
            }
        }
    }
}