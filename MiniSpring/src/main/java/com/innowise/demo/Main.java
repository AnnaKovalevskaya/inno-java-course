package com.innowise.demo;

import com.innowise.demo.minispring.context.MiniApplicationContext;
import com.innowise.demo.services.UserService;
import com.innowise.demo.services.PrototypeBean;

public class Main {
    public static void main(String[] args) {
        MiniApplicationContext context = new MiniApplicationContext("com.innowise.demo");

        UserService userService = context.getBean(UserService.class);
        userService.sendEmail("anna@gmail.com");

        PrototypeBean bean1 = context.getBean(PrototypeBean.class);
        PrototypeBean bean2 = context.getBean(PrototypeBean.class);
        bean1.doSomething();
        bean2.doSomething();

        System.out.println("Beans created successfully");
    }
}
