package com.example.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步配置：给操作日志提供独立线程池，避免日志落库拖慢接口。
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    public static final String OPER_LOG_EXECUTOR = "operLogExecutor";

    @Bean(name = OPER_LOG_EXECUTOR)
    public ThreadPoolTaskExecutor operLogExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("oper-log-");
        // 队列满了用 CallerRunsPolicy：宁可慢一点，也别丢日志
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
