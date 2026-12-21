package com.skillsathi.backend.utility.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configures the bounded executor used for asynchronous email delivery using
 * Java Virtual Threads.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "emailExecutor")
    Executor emailExecutor() {
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("email-vt-");
        executor.setVirtualThreads(true);
        executor.setConcurrencyLimit(20);
        return executor;
    }

}
