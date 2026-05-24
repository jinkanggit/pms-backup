package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.ReminderTypeEnum;
import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.ReminderService;
import com.jinkang.blogservice.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class ReminderServiceImpl implements ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderServiceImpl.class);

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private EmailService emailService;

    @Override
    public void sendReminder(PersonalEvent event, User user) {
        if (event.getReminderType() == null) {
            log.info("事件未设置提醒方式");
            return;
        }

        switch (event.getReminderType()) {
            case SMS:
                sendSmsReminder(event, user.getPhone());
                break;
            case EMAIL:
                // 优先使用事件中保存的邮件地址，否则使用用户默认邮箱
                String emailToSend = event.getReminderEmail();
                if (emailToSend == null || emailToSend.trim().isEmpty()) {
                    emailToSend = user.getEmail();
                }
                sendEmailReminder(event, emailToSend);
                break;
            case WECHAT:
                sendWechatReminder(event, null);
                break;
            case APP_PUSH:
                sendAppPushReminder(event, null);
                break;
            case NONE:
            default:
                log.info("事件不需要发送提醒");
        }
    }

    @Override
    public void sendSmsReminder(PersonalEvent event, String phoneNumber) {
        log.info("========== 准备发送短信提醒 ==========");

        // 检查短信功能是否启用
        boolean smsEnabled = systemConfigService.isConfigEnabled("sms.enabled");
        if (!smsEnabled) {
            log.info("短信功能未启用，请先在系统配置中开启");
            return;
        }

        String smsProvider = systemConfigService.getConfigValue("sms.provider");
        log.info("当前短信服务商: {}", smsProvider);

        if ("aliyun".equals(smsProvider)) {
            sendSmsViaAliyun(event, phoneNumber);
        } else if ("tencent".equals(smsProvider)) {
            sendSmsViaTencent(event, phoneNumber);
        } else {
            log.warn("未配置短信服务商或配置无效");
        }
    }

    private void sendSmsViaAliyun(PersonalEvent event, String phoneNumber) {
        String accessKeyId = systemConfigService.getConfigValue("sms.aliyun.accessKeyId");
        String accessKeySecret = systemConfigService.getConfigValue("sms.aliyun.accessKeySecret");
        String signName = systemConfigService.getConfigValue("sms.aliyun.signName");
        String templateCode = systemConfigService.getConfigValue("sms.aliyun.templateCode");

        if (isEmpty(accessKeyId) || isEmpty(accessKeySecret)) {
            log.warn("阿里云短信配置不完整，请检查系统配置中的 sms.aliyun.accessKeyId 和 sms.aliyun.accessKeySecret");
            return;
        }

        log.info("========== 调用阿里云短信网关发送短信 ==========");
        log.info("签名: {}, 模板: {}, 手机号: {}", signName, templateCode, phoneNumber);

        // TODO: 集成阿里云短信SDK
        // DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", accessKeyId, accessKeySecret);
        // IAcsClient client = new DefaultAcsClient(profile);
        // SendSmsRequest request = new SendSmsRequest();
        // request.setSignName(signName);
        // request.setTemplateCode(templateCode);
        // request.setPhoneNumbers(phoneNumber);
        // request.setTemplateParam("{\"eventTitle\":\"" + event.getEventTitle() + "\"}");

        log.info("短信发送成功（或模拟发送）");
    }

    private void sendSmsViaTencent(PersonalEvent event, String phoneNumber) {
        String appId = systemConfigService.getConfigValue("sms.tencent.appId");
        String appKey = systemConfigService.getConfigValue("sms.tencent.appKey");
        String signName = systemConfigService.getConfigValue("sms.tencent.signName");
        String templateId = systemConfigService.getConfigValue("sms.tencent.templateId");

        if (isEmpty(appId) || isEmpty(appKey)) {
            log.warn("腾讯云短信配置不完整，请检查系统配置中的 sms.tencent.appId 和 sms.tencent.appKey");
            return;
        }

        log.info("========== 调用腾讯云短信网关发送短信 ==========");
        log.info("AppId: {}, 签名: {}, 模板: {}, 手机号: {}", appId, signName, templateId, phoneNumber);

        // TODO: 集成腾讯云短信SDK
        log.info("短信发送成功（或模拟发送）");
    }

    private String buildSmsContent(PersonalEvent event) {
        return "【日程提醒】" + event.getEventTitle();
    }

    @Override
    public void sendEmailReminder(PersonalEvent event, String email) {
        log.info("========== 准备发送邮件提醒 ==========");

        boolean emailEnabled = systemConfigService.isConfigEnabled("email.enabled");
        if (!emailEnabled) {
            log.info("邮件功能未启用，请先在系统配置中开启");
            return;
        }

        String smtpHost = systemConfigService.getConfigValue("email.smtp.host");
        String username = systemConfigService.getConfigValue("email.username");
        String password = systemConfigService.getConfigValue("email.password");

        if (isEmpty(smtpHost) || isEmpty(username) || isEmpty(password)) {
            log.warn("邮件配置不完整，请检查系统配置中的 SMTP 配置");
            return;
        }

        if (isEmpty(email)) {
            log.warn("收件人邮箱为空，无法发送邮件提醒");
            return;
        }

        // 支持多个邮箱，用逗号分隔
        String[] emailArray = email.split(",");
        log.info("========== 发送邮件 ==========");
        log.info("SMTP服务器: {}, 发件人: {}, 收件人数量: {}", smtpHost, username, emailArray.length);

        String subject = "【日程提醒】" + event.getEventTitle();
        String content = String.format("您好！\n\n您有一个即将开始的事务：\n\n事务标题：%s\n开始时间：%s\n结束时间：%s\n优先级：%s\n\n请及时处理。",
                event.getEventTitle(),
                event.getStartTime(),
                event.getEndTime(),
                event.getPriority());

        for (String recipient : emailArray) {
            String trimmedEmail = recipient.trim();
            if (!isEmpty(trimmedEmail)) {
                try {
                    log.info("正在发送邮件到: {}", trimmedEmail);
                    emailService.sendSimpleEmail(trimmedEmail, subject, content);
                    log.info("邮件发送成功: {}", trimmedEmail);
                } catch (Exception e) {
                    log.error("邮件发送失败 [{}]: {}", trimmedEmail, e.getMessage());
                }
            }
        }
        log.info("邮件发送任务完成");
    }

    @Override
    public void sendWechatReminder(PersonalEvent event, String openId) {
        log.info("========== 准备发送微信提醒 ==========");

        boolean wechatEnabled = systemConfigService.isConfigEnabled("wechat.enabled");
        if (!wechatEnabled) {
            log.info("微信功能未启用，请先在系统配置中开启");
            return;
        }

        String appId = systemConfigService.getConfigValue("wechat.appId");
        String appSecret = systemConfigService.getConfigValue("wechat.appSecret");
        String templateId = systemConfigService.getConfigValue("wechat.templateId");

        if (isEmpty(appId) || isEmpty(appSecret)) {
            log.warn("微信配置不完整，请检查系统配置中的 wechat.appId 和 wechat.appSecret");
            return;
        }

        log.info("========== 发送微信模板消息 ==========");
        log.info("AppId: {}, 模板ID: {}, OpenId: {}", appId, templateId, openId);

        // TODO: 集成微信模板消息接口
        // 获取access_token
        // 调用发送模板消息接口

        log.info("微信消息发送成功（或模拟发送）");
    }

    @Override
    public void sendAppPushReminder(PersonalEvent event, String deviceToken) {
        log.info("========== 准备发送应用推送 ==========");
        log.info("TODO: 应用推送服务尚未集成");
    }

    @Override
    public boolean isReminderConfigured() {
        boolean smsConfigured = systemConfigService.isConfigEnabled("sms.enabled") &&
                !isEmpty(systemConfigService.getConfigValue("sms.aliyun.accessKeyId"));
        boolean emailConfigured = systemConfigService.isConfigEnabled("email.enabled") &&
                !isEmpty(systemConfigService.getConfigValue("email.smtp.host"));
        boolean wechatConfigured = systemConfigService.isConfigEnabled("wechat.enabled") &&
                !isEmpty(systemConfigService.getConfigValue("wechat.appId"));

        log.info("短信服务配置状态: {}", smsConfigured);
        log.info("邮件服务配置状态: {}", emailConfigured);
        log.info("微信服务配置状态: {}", wechatConfigured);

        return smsConfigured || emailConfigured || wechatConfigured;
    }

    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
