package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.User;

import java.util.List;

public interface UserService extends IService<User> {

    User login(String username, String password);

    List<User> getAllUsers();

    Page<User> getUserPage(Integer pageNum, Integer pageSize, String username, Long roleId);

    boolean addUser(User user);

    boolean updateUser(User user);

    boolean deleteUser(Long id);

    boolean resetPassword(Long id);

    User getUserById(Long id);
}
