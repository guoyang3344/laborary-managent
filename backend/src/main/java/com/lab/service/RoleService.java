package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    List<Role> getAllRoles();

    Page<Role> getRolePage(Integer pageNum, Integer pageSize);

    boolean addRole(Role role);

    boolean updateRole(Role role);

    boolean deleteRole(Long id);
}
