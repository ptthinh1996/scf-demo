package com.example.scf.config;

import com.example.scf.DemoApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Provides Spring Boot application context for Azure Functions
 * Modern approach without deprecated FunctionInvoker
 */
public class SpringContextProvider {
    
    private static ConfigurableApplicationContext context;
    
    /**
     * Get or create the Spring application context
     * This is thread-safe and ensures only one context is created
     */
    public static synchronized ConfigurableApplicationContext getContext() {
        if (context == null || !context.isActive()) {
            context = SpringApplication.run(DemoApplication.class);
        }
        return context;
    }
    
    /**
     * Get a bean from the Spring context
     */
    public static <T> T getBean(Class<T> beanClass) {
        return getContext().getBean(beanClass);
    }
}
