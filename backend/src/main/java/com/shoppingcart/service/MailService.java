package com.shoppingcart.service;

import com.shoppingcart.dto.response.OrderResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public MailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Async
    public void sendOrderConfirmation(String toEmail, String username, OrderResponse order) {
        try {
            Context ctx = new Context();
            ctx.setVariable("username", username);
            ctx.setVariable("order", order);

            String html = templateEngine.process("email/order-confirmation", ctx);

            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Order Confirmation #" + order.number());
            helper.setText(html, true);
            mailSender.send(msg);
        } catch (MessagingException e) {
            // Log but don't fail the request — email is best-effort
        }
    }
}
