package com.inspection.controller;

import com.inspection.common.Result;
import com.inspection.entity.InspectionPlan;
import com.inspection.service.InspectionPlanService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class InspectionPlanController {

    @Resource
    private InspectionPlanService planService;

    @GetMapping
    public Result<List<InspectionPlan>> list() {
        return Result.success(planService.list());
    }

    @GetMapping("/{id}")
    public Result<InspectionPlan> getById(@PathVariable String id) {
        return Result.success(planService.getById(id));
    }

    @PostMapping
    public Result<InspectionPlan> save(@RequestBody InspectionPlan plan) {
        return Result.success(planService.save(plan));
    }

    @PutMapping("/{id}")
    public Result<InspectionPlan> update(@PathVariable String id, @RequestBody InspectionPlan plan) {
        plan.setId(id);
        return Result.success(planService.save(plan));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        planService.delete(id);
        return Result.success();
    }
}