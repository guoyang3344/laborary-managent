package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Equipment;
import com.lab.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @GetMapping("/list")
    public Result<List<Equipment>> list() {
        return Result.success(equipmentService.getAllEquipments());
    }

    @GetMapping("/by-lab/{laboratoryId}")
    public Result<List<Equipment>> listByLab(@PathVariable Long laboratoryId) {
        return Result.success(equipmentService.getEquipmentsByLaboratoryId(laboratoryId));
    }

    @GetMapping("/page")
    public Result<Page<Equipment>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(required = false) Long laboratoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(equipmentService.getEquipmentPage(pageNum, pageSize, equipmentName, laboratoryId, status));
    }

    @GetMapping("/{id}")
    public Result<Equipment> getById(@PathVariable Long id) {
        Equipment equipment = equipmentService.getEquipmentById(id);
        if (equipment == null) {
            return Result.error("设备不存在");
        }
        return Result.success(equipment);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Equipment equipment) {
        try {
            boolean result = equipmentService.addEquipment(equipment);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Equipment equipment) {
        try {
            boolean result = equipmentService.updateEquipment(equipment);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = equipmentService.deleteEquipment(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
