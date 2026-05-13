package com.inspection.enums;

public enum DeviceStatus {
    NORMAL("正常"),
    ABNORMAL("异常"),
    REPAIRING("维修中"),
    DISABLED("停用");

    private String description;

    DeviceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}