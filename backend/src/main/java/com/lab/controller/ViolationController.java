package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Violation;
import com.lab.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/violation")
public class ViolationController {

    @Autowired
    private ViolationService violationService;

    @GetMapping("/list")
    public Result<List<Violation>> list() {
        return Result.success(violationService.getAllViolations());
    }

    @GetMapping("/page")
    public Result<Page<Violation>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long laboratoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(violationService.getViolationPage(pageNum, pageSize, userId, laboratoryId, status));
    }

    @GetMapping("/{id}")
    public Result<Violation> getById(@PathVariable Long id) {
        Violation violation = violationService.getViolationById(id);
        if (violation == null) {
            return Result.error("违规记录不存在");
        }
        return Result.success(violation);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Violation violation) {
        try {
            boolean result = violationService.createViolation(violation);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/handle/{id}")
    public Result<Boolean> handle(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            Long handlerId = params.get("handlerId") != null ? Long.valueOf(params.get("handlerId").toString()) : null;
            String handleRemark = params.get("handleRemark") != null ? params.get("handleRemark").toString() : null;
            boolean result = violationService.handleViolation(id, handlerId, handleRemark);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
