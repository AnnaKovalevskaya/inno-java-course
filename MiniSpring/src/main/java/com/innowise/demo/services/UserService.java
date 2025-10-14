package com.innowise.demo.services;

import com.innowise.demo.minispring.annotation.Autowired;
import com.innowise.demo.minispring.annotation.Component;
import com.innowise.demo.minispring.lifecycle.InitializingBean;
@Component
public class UserService implements InitializingBean {
    @Autowired
    private EmailService emailService;
    public void sendEmail(String to) {
        emailService.send(to, "Hello from UserService!");
    }
    @Override
    public void afterPropertiesSet() {
        System.out.println("UserService initialized: EmailService injected");
    }
}
