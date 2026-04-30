package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.Role;
import com.lab.mapper.RoleMapper;
import com.lab.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Override
    public List<Role> getAllRoles() {
        return list(new LambdaQueryWrapper<Role>()
                .orderByDesc(Role::getCreateTime));
    }

    @Override
    public Page<Role> getRolePage(Integer pageNum, Integer pageSize) {
        return page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Role>().orderByDesc(Role::getCreateTime));
    }

    @Override
    public boolean addRole(Role role) {
        long count = count(new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleCode, role.getRoleCode()));
        if (count > 0) {
            throw new RuntimeException("角色编码已存在");
        }
        return save(role);
    }

    @Override
    public boolean updateRole(Role role) {
        long count = count(new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleCode, role.getRoleCode())
                .ne(Role::getId, role.getId()));
        if (count > 0) {
            throw new RuntimeException("角色编码已存在");
        }
        return updateById(role);
    }

    @Override
    public boolean deleteRole(Long id) {
        if (id == 1) {
            throw new RuntimeException("超级管理员角色不可删除");
        }
        return removeById(id);
    }
}
