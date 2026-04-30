package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.Equipment;
import com.lab.mapper.EquipmentMapper;
import com.lab.service.EquipmentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment> implements EquipmentService {

    @Override
    public List<Equipment> getAllEquipments() {
        return baseMapper.selectListWithLab();
    }

    @Override
    public List<Equipment> getEquipmentsByLaboratoryId(Long laboratoryId) {
        return list(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getLaboratoryId, laboratoryId)
                .orderByDesc(Equipment::getCreateTime));
    }

    @Override
    public Page<Equipment> getEquipmentPage(Integer pageNum, Integer pageSize, String equipmentName, Long laboratoryId, Integer status) {
        Page<Equipment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(equipmentName)) {
            wrapper.like(Equipment::getEquipmentName, equipmentName)
                    .or().like(Equipment::getEquipmentCode, equipmentName);
        }
        if (laboratoryId != null) {
            wrapper.eq(Equipment::getLaboratoryId, laboratoryId);
        }
        if (status != null) {
            wrapper.eq(Equipment::getStatus, status);
        }
        wrapper.orderByDesc(Equipment::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean addEquipment(Equipment equipment) {
        return save(equipment);
    }

    @Override
    public boolean updateEquipment(Equipment equipment) {
        return updateById(equipment);
    }

    @Override
    public boolean deleteEquipment(Long id) {
        return removeById(id);
    }

    @Override
    public Equipment getEquipmentById(Long id) {
        return baseMapper.selectByIdWithLab(id);
    }
}
