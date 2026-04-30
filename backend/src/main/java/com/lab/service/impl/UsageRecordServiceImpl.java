package com.lab.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.UsageRecord;
import com.lab.mapper.UsageRecordMapper;
import com.lab.service.UsageRecordService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageRecordServiceImpl extends ServiceImpl<UsageRecordMapper, UsageRecord> implements UsageRecordService {

    @Override
    public List<UsageRecord> getAllRecords() {
        return baseMapper.selectListWithDetail();
    }

    @Override
    public Page<UsageRecord> getRecordPage(Integer pageNum, Integer pageSize, Long laboratoryId, Long userId) {
        Page<UsageRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        if (laboratoryId != null) {
            wrapper.eq(UsageRecord::getLaboratoryId, laboratoryId);
        }
        if (userId != null) {
            wrapper.eq(UsageRecord::getUserId, userId);
        }
        wrapper.orderByDesc(UsageRecord::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public UsageRecord getRecordById(Long id) {
        return baseMapper.selectByIdWithDetail(id);
    }

    @Override
    public boolean createRecord(UsageRecord record) {
        if (record.getActualStartTime() != null && record.getActualEndTime() != null) {
            Duration duration = Duration.between(record.getActualStartTime(), record.getActualEndTime());
            record.setUsageHours(new java.math.BigDecimal(duration.toMinutes()).divide(new java.math.BigDecimal(60), 2, java.math.RoundingMode.HALF_UP));
        }
        return save(record);
    }

    @Override
    public boolean updateRecord(UsageRecord record) {
        if (record.getActualStartTime() != null && record.getActualEndTime() != null) {
            Duration duration = Duration.between(record.getActualStartTime(), record.getActualEndTime());
            record.setUsageHours(new java.math.BigDecimal(duration.toMinutes()).divide(new java.math.BigDecimal(60), 2, java.math.RoundingMode.HALF_UP));
        }
        return updateById(record);
    }

    @Override
    public boolean deleteRecord(Long id) {
        return removeById(id);
    }
}
