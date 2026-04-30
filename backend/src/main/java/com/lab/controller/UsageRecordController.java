package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.UsageRecord;
import com.lab.service.UsageRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usage-record")
public class UsageRecordController {

    @Autowired
    private UsageRecordService usageRecordService;

    @GetMapping("/list")
    public Result<List<UsageRecord>> list() {
        return Result.success(usageRecordService.getAllRecords());
    }

    @GetMapping("/page")
    public Result<Page<UsageRecord>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long laboratoryId,
            @RequestParam(required = false) Long userId) {
        return Result.success(usageRecordService.getRecordPage(pageNum, pageSize, laboratoryId, userId));
    }

    @GetMapping("/{id}")
    public Result<UsageRecord> getById(@PathVariable Long id) {
        UsageRecord record = usageRecordService.getRecordById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        return Result.success(record);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody UsageRecord record) {
        try {
            boolean result = usageRecordService.createRecord(record);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody UsageRecord record) {
        try {
            boolean result = usageRecordService.updateRecord(record);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = usageRecordService.deleteRecord(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
