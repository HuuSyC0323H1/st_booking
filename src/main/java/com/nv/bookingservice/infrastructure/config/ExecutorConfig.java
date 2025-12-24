package com.nv.bookingservice.infrastructure.config;

import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
public class ExecutorConfig {

    @Resource
    private ThreadPoolProperties threadPoolProperties;

    @Bean(destroyMethod = "shutdown")
    public ThreadPoolExecutor taskExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactory() {
            private int count = 1;

            @Override
            public Thread newThread(@NotNull Runnable r) {
                Thread thread = new Thread(r);
                thread.setName(threadPoolProperties.getThreadName() + count++);
                return thread;
            }
        };
        return new ThreadPoolExecutor(
                threadPoolProperties.getSizeMin(),
                threadPoolProperties.getSizeMax(),
                threadPoolProperties.getKeepAlive(),
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(threadPoolProperties.getCapacity()), // workQueue
                namedThreadFactory,
                new ThreadPoolExecutor.CallerRunsPolicy() // handler cho rejected tasks
        );
    }
}
