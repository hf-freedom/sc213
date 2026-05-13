package com.inspection.entity;

import com.inspection.enums.DeviceStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Device {
    private String id;
    private String name;
    private String code;
    private String location;
    private DeviceStatus status;
    private Integer healthScore;
    private String inspector;
    private LocalDateTime lastInspectionTime;
    private LocalDateTime createTime;
    private List<Integer> healthHistory;

    public Device() {
        this.healthScore = 100;
        this.status = DeviceStatus.NORMAL;
        this.createTime = LocalDateTime.now();
        this.healthHistory = new ArrayList<>();
        this.healthHistory.add(100);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }
    public Integer getHealthScore() { return healthScore; }
    public void setHealthScore(Integer healthScore) { this.healthScore = healthScore; }
    public String getInspector() { return inspector; }
    public void setInspector(String inspector) { this.inspector = inspector; }
    public LocalDateTime getLastInspectionTime() { return lastInspectionTime; }
    public void setLastInspectionTime(LocalDateTime lastInspectionTime) { this.lastInspectionTime = lastInspectionTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public List<Integer> getHealthHistory() { return healthHistory; }
    public void setHealthHistory(List<Integer> healthHistory) { this.healthHistory = healthHistory; }
}