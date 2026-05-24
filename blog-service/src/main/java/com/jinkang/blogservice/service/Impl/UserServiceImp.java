package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.repository.UserRepository;
import com.jinkang.blogservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class UserServiceImp implements UserService {

    @Resource
    private UserRepository userRepository;

    @Override
    public User getUserByUserName(String userName) {
        if (userName == null) {
            return null;
        }
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            if (userName.equals(user.getUserName())) {
                return user;
            }
        }
        return null;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void createUser(UserModel user) {
        User user1 = new ObjectMapper().convertValue(user, User.class);
        userRepository.save(user1);
    }

    @Override
    public void updateUser(UserModel user) {
        User updateUser = new ObjectMapper().convertValue(user, User.class);
        userRepository.saveAndFlush(updateUser);
    }

    @Override
    public void deleteUser(int id) {
        userRepository.deleteById(id);
    }
}