package com.innowise.demo.minispring.context;

import com.innowise.demo.minispring.annotation.Autowired;
import com.innowise.demo.minispring.annotation.Component;
import com.innowise.demo.minispring.annotation.Scope;
import com.innowise.demo.minispring.lifecycle.InitializingBean;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class MiniApplicationContext {

    private final Map<Class<?>, Object> singletonBeans = new HashMap<>();
    private final Map<Class<?>, List<Class<?>>> dependencies = new HashMap<>();
    private final String basePackage;

    public MiniApplicationContext(String basePackage) {
        this.basePackage = basePackage;
        scanAndRegisterBeans();
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        if (type.isAnnotationPresent(Scope.class)) {
            Scope scope = type.getAnnotation(Scope.class);
            if ("prototype".equals(scope.value())) {
                return (T) createBean(type);
            }
        }
        if (!singletonBeans.containsKey(type)) {
            singletonBeans.put(type, createBean(type));
        }
        return (T) singletonBeans.get(type);
    }

    private void scanAndRegisterBeans() {
        List<Class<?>> componentClasses = findComponentClasses(basePackage);
        for (Class<?> clazz : componentClasses) {
            if (!singletonBeans.containsKey(clazz)) {
                singletonBeans.put(clazz, createBean(clazz));
            }
        }
    }

    private Object createBean(Class<?> clazz) {
        try {
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object bean = constructor.newInstance();

            injectDependencies(bean);

            if (bean instanceof InitializingBean) {
                ((InitializingBean) bean).afterPropertiesSet();
            }

            return bean;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + clazz.getName(), e);
        }
    }

    private void injectDependencies(Object bean) {
        Field[] fields = bean.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(Autowired.class)) {
                field.setAccessible(true);
                Class<?> fieldType = field.getType();
                try {
                    Object dependency = getBean(fieldType);
                    field.set(bean, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Failed to inject dependency: " + fieldType.getName(), e);
                }
            }
        }
    }

    private List<Class<?>> findComponentClasses(String packageName) {
        List<Class<?>> classes = new ArrayList<>();
        String packagePath = packageName.replace('.', '/');
        try {
            Enumeration<URL> resources = Thread.currentThread().getContextClassLoader().getResources(packagePath);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if ("file".equals(resource.getProtocol())) {
                    File directory = new File(resource.getFile());
                    if (directory.exists()) {
                        classes.addAll(findClasses(directory, packageName));
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan package: " + packageName, e);
        }
        return classes.stream()
                .filter(clazz -> clazz.isAnnotationPresent(Component.class))
                .collect(Collectors.toList());
    }

    private List<Class<?>> findClasses(File directory, String packageName) {
        List<Class<?>> classes = new ArrayList<>();
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    classes.addAll(findClasses(file, packageName + "." + file.getName()));
                } else if (file.getName().endsWith(".class")) {
                    String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                    try {
                        Class<?> clazz = Class.forName(className);
                        classes.add(clazz);
                    } catch (ClassNotFoundException e) {
                        System.err.println("Class not found: " + className + " — skipping");
                    }
                }
            }
        }
        return classes;
    }
}