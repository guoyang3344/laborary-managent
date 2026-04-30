package com.lab.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.Violation;
import com.lab.mapper.ViolationMapper;
import com.lab.service.ViolationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ViolationServiceImpl extends ServiceImpl<ViolationMapper, Violation> implements ViolationService {

    @Override
    public List<Violation> getAllViolations() {
        return baseMapper.selectListWithDetail();
    }

    @Override
    public Page<Violation> getViolationPage(Integer pageNum, Integer pageSize, Long userId, Long laboratoryId, Integer status) {
        Page<Violation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Violation> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Violation::getUserId, userId);
        }
        if (laboratoryId != null) {
            wrapper.eq(Violation::getLaboratoryId, laboratoryId);
        }
        if (status != null) {
            wrapper.eq(Violation::getStatus, status);
        }
        wrapper.orderByDesc(Violation::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public Violation getViolationById(Long id) {
        return baseMapper.selectByIdWithDetail(id);
    }

    @Override
    public boolean createViolation(Violation violation) {
        violation.setViolationNo("VIO" + IdUtil.getSnowflakeNextIdStr());
        violation.setStatus(0);
        if (violation.getViolationTime() == null) {
            violation.setViolationTime(LocalDateTime.now());
        }
        return save(violation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleViolation(Long id, Long handlerId, String handleRemark) {
        Violation violation = getById(id);
        if (violation == null) {
            throw new RuntimeException("违规记录不存在");
        }
        if (violation.getStatus() == 1) {
            throw new RuntimeException("该违规记录已处理");
        }

        violation.setStatus(1);
        violation.setHandlerId(handlerId);
        violation.setHandleRemark(handleRemark);
        violation.setHandleTime(LocalDateTime.now());
        return updateById(violation);
    }
}
