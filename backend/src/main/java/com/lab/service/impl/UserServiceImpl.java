package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.User;
import com.lab.mapper.UserMapper;
import com.lab.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String DEFAULT_PASSWORD = "123456";

    @Override
    public User login(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getStatus, 1));
        if (user == null) {
            throw new RuntimeException("用户不存在或已被禁用");
        }
        if (!password.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        user.setPassword(null);
        return baseMapper.selectByIdWithRole(user.getId());
    }

    @Override
    public List<User> getAllUsers() {
        return baseMapper.selectListWithRole();
    }

    @Override
    public Page<User> getUserPage(Integer pageNum, Integer pageSize, String username, Long roleId) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username)
                    .or().like(User::getRealName, username);
        }
        if (roleId != null) {
            wrapper.eq(User::getRoleId, roleId);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean addUser(User user) {
        long count = count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(DEFAULT_PASSWORD);
        }
        user.setStatus(1);
        return save(user);
    }

    @Override
    public boolean updateUser(User user) {
        User existing = getById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!existing.getUsername().equals(user.getUsername())) {
            long count = count(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, user.getUsername())
                    .ne(User::getId, user.getId()));
            if (count > 0) {
                throw new RuntimeException("用户名已存在");
            }
        }
        user.setPassword(null);
        return updateById(user);
    }

    @Override
    public boolean deleteUser(Long id) {
        if (id == 1) {
            throw new RuntimeException("超级管理员不可删除");
        }
        return removeById(id);
    }

    @Override
    public boolean resetPassword(Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword(DEFAULT_PASSWORD);
        return updateById(user);
    }

    @Override
    public User getUserById(Long id) {
        return baseMapper.selectByIdWithRole(id);
    }
}
