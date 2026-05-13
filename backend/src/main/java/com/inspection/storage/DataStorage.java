package com.inspection.storage;

import com.inspection.entity.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStorage {
    public static final Map<String, Device> DEVICE_MAP = new ConcurrentHashMap<>();
    public static final Map<String, InspectionPlan> PLAN_MAP = new ConcurrentHashMap<>();
    public static final Map<String, InspectionTask> TASK_MAP = new ConcurrentHashMap<>();
    public static final Map<String, RepairOrder> REPAIR_ORDER_MAP = new ConcurrentHashMap<>();
}