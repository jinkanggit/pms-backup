package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.QUser;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.repository.UserRepository;
import com.jinkang.blogservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Service
public class UserServiceImp implements UserService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private UserRepository userRepository;

    JPAQueryFactory jpaQueryFactory;

    public UserServiceImp(EntityManager entityManager) {
        this.jpaQueryFactory = new JPAQueryFactory(entityManager);
    }


    @Override
    public User getUserByUserName(String userName) {
        if (userName == null) {
            return null;
        }
        QUser qUser = QUser.user;
        return jpaQueryFactory.selectFrom(qUser).where(qUser.userName.eq(userName))
                .fetchOne();
    }

    public List<User> findAll() {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QUser qUser = QUser.user;
        return queryFactory.selectFrom(qUser)
                .offset(0)
                .limit(999)
                .fetch();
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
