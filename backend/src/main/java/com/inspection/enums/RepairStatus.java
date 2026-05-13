package com.inspection.enums;

public enum RepairStatus {
    PENDING("待处理"),
    IN_PROGRESS("维修中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private String description;

    RepairStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}