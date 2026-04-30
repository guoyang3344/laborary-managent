package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.Violation;

import java.util.List;

public interface ViolationService extends IService<Violation> {

    List<Violation> getAllViolations();

    Page<Violation> getViolationPage(Integer pageNum, Integer pageSize, Long userId, Long laboratoryId, Integer status);

    Violation getViolationById(Long id);

    boolean createViolation(Violation violation);

    boolean handleViolation(Long id, Long handlerId, String handleRemark);
}
