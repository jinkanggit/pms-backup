package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.repository.UserRepository;
import com.jinkang.blogservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class UserServiceImp implements UserService {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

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
    public PageResult<User> getUserPage(PageRequest pageRequest) {
        org.springframework.data.domain.Page<User> page = userRepository.findAll(pageRequest);
        return new PageResult<>(page.getContent(), pageRequest, page.getTotalElements());
    }

    @Override
    public void createUser(UserModel user) {
        User user1 = objectMapper.convertValue(user, User.class);
        userRepository.save(user1);
    }

    @Override
    public void updateUser(UserModel user) {
        User updateUser = objectMapper.convertValue(user, User.class);
        userRepository.saveAndFlush(updateUser);
    }

    @Override
    public void deleteUser(int id) {
        userRepository.deleteById(id);
    }

    @Override
    public User findById(Integer id) {
        return userRepository.findById(id).orElse(null);
    }
}