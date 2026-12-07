package com.chelios.game.admin.control;

import com.chelios.game.admin.config.AdminControlProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * 运维告警邮件发送。SMTP 配置来自初始化向导，发送失败只记录日志，不影响监控主流程。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertMailService {

    private final AdminControlProperties properties;

    public boolean send(String subject, String body) {
        AdminControlProperties.Email email = properties.getMonitor().getEmail();
        if (!email.isEnabled() || email.getTo() == null || email.getTo().isEmpty()) {
            return false;
        }
        try {
            JavaMailSenderImpl sender = sender(email);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(email.getFrom());
            message.setTo(java.util.Objects.requireNonNull(email.getTo().toArray(String[]::new)));
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
            return true;
        } catch (Exception e) {
            log.warn("告警邮件发送失败: {}", e.getMessage());
            return false;
        }
    }

    public boolean sendTest() {
        return send("[Chelios Game] 测试邮件",
                "这是一封来自运营后台服务监控的测试邮件。收到说明 SMTP 配置可用。");
    }

    private JavaMailSenderImpl sender(AdminControlProperties.Email email) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(email.getHost());
        sender.setPort(email.getPort());
        sender.setUsername(email.getUsername());
        sender.setPassword(email.getPassword());
        sender.setDefaultEncoding("UTF-8");
        Properties mailProperties = new Properties();
        String encryption = email.getEncryption() == null ? "SSL" : email.getEncryption().toUpperCase();
        if ("SSL".equals(encryption)) {
            mailProperties.put("mail.smtp.ssl.enable", "true");
        } else if ("STARTTLS".equals(encryption)) {
            mailProperties.put("mail.smtp.starttls.enable", "true");
        }
        if (email.getUsername() != null && !email.getUsername().isBlank()) {
            mailProperties.put("mail.smtp.auth", "true");
        }
        sender.setJavaMailProperties(mailProperties);
        return sender;
    }
}
