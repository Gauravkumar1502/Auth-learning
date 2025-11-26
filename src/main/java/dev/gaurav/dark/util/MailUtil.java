package dev.gaurav.dark.util;

import dev.gaurav.dark.enums.PlatformType;
import dev.gaurav.dark.properties.ServerProperties;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailUtil {
    private final TemplateEngine templateEngine;
    private final JavaMailSender mailSender;
    private final ServerProperties serverProperties;

    public void send(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("Mail successfully sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send mail to {}: {}", to, e.getMessage());
        }
    }

    public void sendRegistrationMail(String to, PlatformType platformType, String verificationLinkORCode, Duration expireIn) {
        log.info("sendRegistrationMail service thread name: {}", Thread.currentThread().getName());
        String subject = "Welcome to Our App! Please Verify Your Email";

        Map<String, Object> model = new HashMap<>();
        model.put("platformType", platformType);
        model.put("baseUrl", serverProperties.getFullUrl());
        model.put("verificationLinkORCode", verificationLinkORCode);
        model.put("expireIn", expireIn);

        StringOutput output = new StringOutput();
        templateEngine.render("email-verification2.jte", model, output);
        String body = output.toString();

        send(to, subject, body);
    }

}
