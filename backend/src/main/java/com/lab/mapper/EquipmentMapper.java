package com.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.entity.Equipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EquipmentMapper extends BaseMapper<Equipment> {

    @Select("SELECT e.*, l.lab_name as laboratory_name FROM lab_equipment e " +
            "LEFT JOIN lab_laboratory l ON e.laboratory_id = l.id " +
            "WHERE e.deleted = 0 ORDER BY e.create_time DESC")
    List<Equipment> selectListWithLab();

    @Select("SELECT e.*, l.lab_name as laboratory_name FROM lab_equipment e " +
            "LEFT JOIN lab_laboratory l ON e.laboratory_id = l.id " +
            "WHERE e.id = #{id} AND e.deleted = 0")
    Equipment selectByIdWithLab(Long id);
}
