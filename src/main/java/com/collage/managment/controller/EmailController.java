package com.collage.managment.controller;

import com.collage.managment.entity.User;
import com.collage.managment.repo.UserRepository;
import com.collage.managment.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
//@RequestMapping("/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

//    @GetMapping("/send")
//    public String sendEmail(
//            @RequestParam String to,
//            @RequestParam String subject,
//            @RequestParam String body) {
//
//        emailService.sendEmail(to, subject, body);
//        return "Email sent successfully!";
//    }


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private int generatedOtp;
    private String emailForReset;

    //Send OTP
    @PostMapping("/forget-password")
    public String forgotPassword(@RequestParam String email) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user == null) {
            return "User not found with this email!";
        }

        generatedOtp = emailService.sendOtp(email);
        emailForReset = email;
        return "OTP sent successfully!";
    }

    // Verify OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam int otp) {
        if (otp == generatedOtp) {
            return "OTP verified successfully!";
        } else {
            return "Invalid OTP!";
        }
    }

    // Reset Password
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String newPassword) {
        if (emailForReset == null) {
            return "Please request OTP first!";
        }

        Optional<User> optionalUser  = userRepository.findByEmail(emailForReset);
        if (optionalUser .isEmpty()) {
            return "User not found!";
        }
        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return "Password reset successfully!";
    }
}

