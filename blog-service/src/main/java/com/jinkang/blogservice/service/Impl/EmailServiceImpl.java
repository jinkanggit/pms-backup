package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Resource
    private SystemConfigService systemConfigService;

    private JavaMailSenderImpl getMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        String host = systemConfigService.getConfigValue("email.smtp.host");
        String port = systemConfigService.getConfigValue("email.smtp.port");
        String username = systemConfigService.getConfigValue("email.username");
        String password = systemConfigService.getConfigValue("email.password");
        String sslEnabled = systemConfigService.getConfigValue("email.smtp.ssl");
        
        mailSender.setHost(host);
        mailSender.setPort(Integer.parseInt(port != null ? port : "587"));
        mailSender.setUsername(username);
        mailSender.setPassword(password);
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");
        
        int portNum = Integer.parseInt(port != null ? port : "587");
        
        if ("true".equalsIgnoreCase(sslEnabled) || portNum == 465) {
            // SSL配置
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.port", port);
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.fallback", "false");
        } else {
            // TLS配置
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }
        
        return mailSender;
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String content) {
        log.info("发送简单邮件: to={}, subject={}", to, subject);
        
        boolean emailEnabled = systemConfigService.isConfigEnabled("email.enabled");
        if (!emailEnabled) {
            throw new RuntimeException("邮件功能未启用，请先在系统配置中开启");
        }
        
        JavaMailSender mailSender = getMailSender();
        
        SimpleMailMessage message = new SimpleMailMessage();
        String from = systemConfigService.getConfigValue("email.from");
        if (from == null || from.isEmpty()) {
            from = systemConfigService.getConfigValue("email.username");
        }
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
        log.info("简单邮件发送成功");
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        log.info("发送HTML邮件: to={}, subject={}", to, subject);
        
        boolean emailEnabled = systemConfigService.isConfigEnabled("email.enabled");
        if (!emailEnabled) {
            throw new RuntimeException("邮件功能未启用，请先在系统配置中开启");
        }
        
        JavaMailSender mailSender = getMailSender();
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            String from = systemConfigService.getConfigValue("email.from");
            if (from == null || from.isEmpty()) {
                from = systemConfigService.getConfigValue("email.username");
            }
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("HTML邮件发送成功");
        } catch (MessagingException e) {
            log.error("HTML邮件发送失败", e);
            throw new RuntimeException("邮件发送失败: " + e.getMessage());
        }
    }

    @Override
    public boolean testEmailConnection() {
        log.info("测试邮件服务器连接");
        
        try {
            JavaMailSenderImpl mailSender = getMailSender();
            mailSender.testConnection();
            log.info("邮件服务器连接测试成功");
            return true;
        } catch (MessagingException e) {
            log.error("邮件服务器连接测试失败", e);
            return false;
        }
    }
}
