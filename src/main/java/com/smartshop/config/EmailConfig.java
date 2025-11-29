
package com.smartshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class EmailConfig {

    @Bean
    public JavaMailSender javaMailSender() {
        // Return a dummy mail sender that won't actually send emails
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        // Configure with dummy settings
        mailSender.setHost("localhost");
        mailSender.setPort(25);
        mailSender.setUsername("dummy@smartshop.com");
        mailSender.setPassword("dummy");
        return mailSender;
    }
}
