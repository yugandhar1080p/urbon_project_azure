package com.ttw.urbon.serviceimpl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.ttw.urbon.constants.UserConstants;
import com.ttw.urbon.service.UserEmailService;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserEmailServiceImpl implements UserEmailService {

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Override
    @Async
    public void sendRegistrationMail(
            String userId,
            String fullName,
            String mobileNumber,
            String email) {

    	log.info("Started sending registration email to {}", email);
        try {
            if (!StringUtils.hasText(userId)
                    || !StringUtils.hasText(fullName)
                    || !StringUtils.hasText(mobileNumber)
                    || !StringUtils.hasText(email)) {
                throw new IllegalArgumentException(
                        UserConstants.EMAIL_REQUIRED);
            }

            Context context = new Context();

            context.setVariable("userId", userId);
            context.setVariable("fullName", fullName);
            context.setVariable("mobileNumber", mobileNumber);
            context.setVariable("email", email);

            String htmlContent = templateEngine.process(
                    UserConstants.REGISTRATION_EMAIL_TEMPLATE,
                    context);

            MimeMessage mimeMessage =
                    javaMailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true);

            helper.setFrom(senderEmail);
            helper.setTo(email);
            helper.setSubject(
                    UserConstants.REGISTRATION_EMAIL_SUBJECT);
            helper.setText(htmlContent, true);

            javaMailSender.send(mimeMessage);

            log.info("Registration email sent successfully to {}", email);

        } catch (Exception exception) {
            log.error(
            		"Exception while sending registration email to {} {}",
                    email, exception.getMessage(), exception);
        }
    }
}