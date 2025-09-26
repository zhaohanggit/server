package com.winter.controller;

import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {
    public static final Executor REPORT_EXEC = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r);
        t.setName("report-http-" + t.getId());
        t.setDaemon(true);
        return t;
    });
}

