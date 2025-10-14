package com.innowise.demo.services;

import com.innowise.demo.minispring.annotation.Component;

@Component
public class EmailService {
    public void send(String to, String message) {
        System.out.println("Email sent to " + to + ": " + message);
    }
}