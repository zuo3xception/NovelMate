package com.myagent.novelmate.infrastructure.config;

import com.myagent.novelmate.infrastructure.trace.TraceExecutor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 异步执行配置
 * <p>
 * 配置支持链路追踪的异步执行器。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * 创建支持链路追踪的异步执行器
     */
    @Bean
    public TraceExecutor traceExecutor() {
        // 线程池大小：CPU 核数 * 2
        int poolSize = Runtime.getRuntime().availableProcessors() * 2;
        return new TraceExecutor(poolSize);
    }
}