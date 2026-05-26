package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.PersonalEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PersonalEventRepository extends JpaRepository<PersonalEvent, Integer> {

    List<PersonalEvent> findByUserIdAndIsDeletedFalse(Integer userId);

    List<PersonalEvent> findByUserIdAndStartTimeBetweenAndIsDeletedFalse(Integer userId, LocalDateTime start, LocalDateTime end);

    List<PersonalEvent> findByUserIdAndStatusAndIsDeletedFalse(Integer userId, com.jinkang.blogservice.enumerate.EventStatusEnum status);

    List<PersonalEvent> findByStatusAndIsDeletedFalse(com.jinkang.blogservice.enumerate.EventStatusEnum status);

    List<PersonalEvent> findByUserIdAndPriorityAndIsDeletedFalse(Integer userId, com.jinkang.blogservice.enumerate.EventPriorityEnum priority);

    List<PersonalEvent> findByUserIdAndCategoryAndIsDeletedFalse(Integer userId, com.jinkang.blogservice.enumerate.EventCategoryEnum category);

    List<PersonalEvent> findByPriorityAndIsDeletedFalse(com.jinkang.blogservice.enumerate.EventPriorityEnum priority);

    List<PersonalEvent> findByCategoryAndIsDeletedFalse(com.jinkang.blogservice.enumerate.EventCategoryEnum category);

    List<PersonalEvent> findByIsDeletedFalse();

    List<PersonalEvent> findByReminderSentFalseAndStartTimeBeforeAndIsDeletedFalse(LocalDateTime time);

    List<PersonalEvent> findByUserIdAndReminderSentFalseAndStartTimeBeforeAndIsDeletedFalse(Integer userId, LocalDateTime time);
}
