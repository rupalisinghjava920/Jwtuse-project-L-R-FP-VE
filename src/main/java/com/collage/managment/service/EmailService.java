//package com.collage.managment.service;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailService {
//
//    @Autowired
//    private JavaMailSender mailSender;
//
//    public void sendEmail(String toEmail, String subject, String body) {
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setFrom("send opt code send");
//        message.setTo(toEmail);
//        message.setSubject(subject);
//        message.setText(body);
//
//        mailSender.send(message);
//
//        System.out.println("Mail sent successfully to: " + toEmail);
//    }
//}

package com.collage.managment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public int sendOtp(String toEmail) {

        int otp = new Random().nextInt(900000) + 100000;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rupalisinghjava920@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Password Reset OTP");
        message.setText("Your OTP for password reset is: " + otp);

        mailSender.send(message);

        System.out.println("OTP sent successfully to: " + toEmail);
        return otp;
    }
}


