package com.innowise.demo.services;

import com.innowise.demo.minispring.annotation.Component;
import com.innowise.demo.minispring.annotation.Scope;

@Component
@Scope("prototype")
public class PrototypeBean {
    public void doSomething() {
        System.out.println("New PrototypeBean instance");
    }
}