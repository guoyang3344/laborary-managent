package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.UsageRecord;

import java.util.List;

public interface UsageRecordService extends IService<UsageRecord> {

    List<UsageRecord> getAllRecords();

    Page<UsageRecord> getRecordPage(Integer pageNum, Integer pageSize, Long laboratoryId, Long userId);

    UsageRecord getRecordById(Long id);

    boolean createRecord(UsageRecord record);

    boolean updateRecord(UsageRecord record);

    boolean deleteRecord(Long id);
}
