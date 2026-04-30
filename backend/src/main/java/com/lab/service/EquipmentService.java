package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.Equipment;

import java.util.List;

public interface EquipmentService extends IService<Equipment> {

    List<Equipment> getAllEquipments();

    List<Equipment> getEquipmentsByLaboratoryId(Long laboratoryId);

    Page<Equipment> getEquipmentPage(Integer pageNum, Integer pageSize, String equipmentName, Long laboratoryId, Integer status);

    boolean addEquipment(Equipment equipment);

    boolean updateEquipment(Equipment equipment);

    boolean deleteEquipment(Long id);

    Equipment getEquipmentById(Long id);
}
