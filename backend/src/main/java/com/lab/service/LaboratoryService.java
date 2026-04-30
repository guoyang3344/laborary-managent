package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.Laboratory;

import java.util.List;

public interface LaboratoryService extends IService<Laboratory> {

    List<Laboratory> getAllLaboratories();

    Page<Laboratory> getLaboratoryPage(Integer pageNum, Integer pageSize, String labName, Integer status);

    boolean addLaboratory(Laboratory laboratory);

    boolean updateLaboratory(Laboratory laboratory);

    boolean deleteLaboratory(Long id);
}
