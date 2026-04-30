package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Laboratory;
import com.lab.service.LaboratoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/laboratory")
public class LaboratoryController {

    @Autowired
    private LaboratoryService laboratoryService;

    @GetMapping("/list")
    public Result<List<Laboratory>> list() {
        return Result.success(laboratoryService.getAllLaboratories());
    }

    @GetMapping("/page")
    public Result<Page<Laboratory>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String labName,
            @RequestParam(required = false) Integer status) {
        return Result.success(laboratoryService.getLaboratoryPage(pageNum, pageSize, labName, status));
    }

    @GetMapping("/{id}")
    public Result<Laboratory> getById(@PathVariable Long id) {
        Laboratory laboratory = laboratoryService.getById(id);
        if (laboratory == null) {
            return Result.error("实验室不存在");
        }
        return Result.success(laboratory);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Laboratory laboratory) {
        try {
            boolean result = laboratoryService.addLaboratory(laboratory);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Laboratory laboratory) {
        try {
            boolean result = laboratoryService.updateLaboratory(laboratory);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = laboratoryService.deleteLaboratory(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
