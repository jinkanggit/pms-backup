package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.User;

public interface ReminderService {

    void sendReminder(PersonalEvent event, User user);

    void sendSmsReminder(PersonalEvent event, String phoneNumber);

    void sendEmailReminder(PersonalEvent event, String email);

    void sendWechatReminder(PersonalEvent event, String openId);

    void sendAppPushReminder(PersonalEvent event, String deviceToken);

    boolean isReminderConfigured();
}
