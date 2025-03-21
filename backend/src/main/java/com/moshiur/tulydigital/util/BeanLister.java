package com.moshiur.tulydigital.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class BeanLister implements CommandLineRunner {

    private final ApplicationContext applicationContext;

    public BeanLister(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) {
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        Arrays.stream(beanNames).sorted().forEach(System.out::println);
    }
}

