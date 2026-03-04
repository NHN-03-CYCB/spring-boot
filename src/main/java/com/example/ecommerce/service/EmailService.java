package com.example.ecommerce.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendVerificationEmail(String toEmail, String token) {
        String recipientAddress = toEmail;
        String subject = "Xác thực tài khoản của bạn";
        // Link này trỏ đến trang xác thực trên frontend của bạn
        String confirmationUrl = "http://localhost:5173/verify-email?token=" + token;
        String message = "Đăng ký thành công. Vui lòng click vào đường link dưới đây để kích hoạt tài khoản của bạn:\n";

        SimpleMailMessage email = new SimpleMailMessage();
        email.setTo(recipientAddress);
        email.setSubject(subject);
        email.setText(message + confirmationUrl);
        mailSender.send(email);
    }
}