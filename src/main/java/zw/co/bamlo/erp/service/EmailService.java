package zw.co.bamlo.erp.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import zw.co.bamlo.erp.payload.request.MailBody;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;

    public void sendSimpleMessage(MailBody mailBody) {
        try {
            // Create the email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(mailBody.to());
            message.setSubject(mailBody.subject());
            message.setText(mailBody.text());
            message.setFrom("magodiedwin@gmail.com");

            // Send the email
            mailSender.send(message);
            logger.info("Email sent to: {}", mailBody.to());
        } catch (Exception e) {
            logger.error("Error while sending email to {}: {}", mailBody.to(), e.getMessage());
        }
    }
}