package com.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.entity.Violation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ViolationMapper extends BaseMapper<Violation> {

    @Select("SELECT v.*, u.real_name as user_name, l.lab_name as laboratory_name, h.real_name as handler_name " +
            "FROM lab_violation v " +
            "LEFT JOIN sys_user u ON v.user_id = u.id " +
            "LEFT JOIN lab_laboratory l ON v.laboratory_id = l.id " +
            "LEFT JOIN sys_user h ON v.handler_id = h.id " +
            "WHERE v.deleted = 0 ORDER BY v.create_time DESC")
    List<Violation> selectListWithDetail();

    @Select("SELECT v.*, u.real_name as user_name, l.lab_name as laboratory_name, h.real_name as handler_name " +
            "FROM lab_violation v " +
            "LEFT JOIN sys_user u ON v.user_id = u.id " +
            "LEFT JOIN lab_laboratory l ON v.laboratory_id = l.id " +
            "LEFT JOIN sys_user h ON v.handler_id = h.id " +
            "WHERE v.id = #{id} AND v.deleted = 0")
    Violation selectByIdWithDetail(Long id);
}
