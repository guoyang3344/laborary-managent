package com.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.entity.UsageRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UsageRecordMapper extends BaseMapper<UsageRecord> {

    @Select("SELECT u.*, l.lab_name as laboratory_name, us.real_name as user_name " +
            "FROM lab_usage_record u " +
            "LEFT JOIN lab_laboratory l ON u.laboratory_id = l.id " +
            "LEFT JOIN sys_user us ON u.user_id = us.id " +
            "WHERE u.deleted = 0 ORDER BY u.create_time DESC")
    List<UsageRecord> selectListWithDetail();

    @Select("SELECT u.*, l.lab_name as laboratory_name, us.real_name as user_name " +
            "FROM lab_usage_record u " +
            "LEFT JOIN lab_laboratory l ON u.laboratory_id = l.id " +
            "LEFT JOIN sys_user us ON u.user_id = us.id " +
            "WHERE u.id = #{id} AND u.deleted = 0")
    UsageRecord selectByIdWithDetail(Long id);
}
