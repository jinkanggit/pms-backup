package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.model.UserModel;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface UserService {

    User getUserByUserName(String userName);

    /**
     * 查询所有用户列表
     */
    List<User> findAll();

    /**
     * 分页查询用户列表
     */
    PageResult<User> getUserPage(PageRequest pageRequest);

    /**
     * 添加用户
     */
    void createUser(UserModel user);

    /**
     * 修改用户信息
     */
    void updateUser(UserModel user);

    /**
     * 删除用户
     */
    void deleteUser(int id);

    /**
     * 根据ID查询用户
     */
    User findById(Integer id);
}
