package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.Laboratory;
import com.lab.mapper.LaboratoryMapper;
import com.lab.service.LaboratoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class LaboratoryServiceImpl extends ServiceImpl<LaboratoryMapper, Laboratory> implements LaboratoryService {

    @Override
    public List<Laboratory> getAllLaboratories() {
        return list(new LambdaQueryWrapper<Laboratory>()
                .eq(Laboratory::getStatus, 1)
                .orderByDesc(Laboratory::getCreateTime));
    }

    @Override
    public Page<Laboratory> getLaboratoryPage(Integer pageNum, Integer pageSize, String labName, Integer status) {
        Page<Laboratory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Laboratory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(labName)) {
            wrapper.like(Laboratory::getLabName, labName)
                    .or().like(Laboratory::getLabCode, labName);
        }
        if (status != null) {
            wrapper.eq(Laboratory::getStatus, status);
        }
        wrapper.orderByDesc(Laboratory::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean addLaboratory(Laboratory laboratory) {
        if (StringUtils.hasText(laboratory.getLabCode())) {
            long count = count(new LambdaQueryWrapper<Laboratory>()
                    .eq(Laboratory::getLabCode, laboratory.getLabCode()));
            if (count > 0) {
                throw new RuntimeException("实验室编号已存在");
            }
        }
        return save(laboratory);
    }

    @Override
    public boolean updateLaboratory(Laboratory laboratory) {
        if (StringUtils.hasText(laboratory.getLabCode())) {
            long count = count(new LambdaQueryWrapper<Laboratory>()
                    .eq(Laboratory::getLabCode, laboratory.getLabCode())
                    .ne(Laboratory::getId, laboratory.getId()));
            if (count > 0) {
                throw new RuntimeException("实验室编号已存在");
            }
        }
        return updateById(laboratory);
    }

    @Override
    public boolean deleteLaboratory(Long id) {
        return removeById(id);
    }
}
