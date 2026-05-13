package com.inspection.entity;

import com.inspection.enums.RepairStatus;
import java.time.LocalDateTime;

public class RepairOrder {
    private String id;
    private String taskId;
    private String deviceId;
    private String deviceName;
    private String abnormalDescription;
    private RepairStatus status;
    private String repairer;
    private String repairContent;
    private LocalDateTime createTime;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
    public String getAbnormalDescription() { return abnormalDescription; }
    public void setAbnormalDescription(String abnormalDescription) { this.abnormalDescription = abnormalDescription; }
    public RepairStatus getStatus() { return status; }
    public void setStatus(RepairStatus status) { this.status = status; }
    public String getRepairer() { return repairer; }
    public void setRepairer(String repairer) { this.repairer = repairer; }
    public String getRepairContent() { return repairContent; }
    public void setRepairContent(String repairContent) { this.repairContent = repairContent; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
}