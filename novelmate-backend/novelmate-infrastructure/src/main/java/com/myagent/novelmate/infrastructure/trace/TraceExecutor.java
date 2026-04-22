package com.myagent.novelmate.infrastructure.trace;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 链路追踪异步执行器
 * <p>
 * 提供支持链路传递的异步执行能力，确保异步任务中的日志能够关联到原始请求。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Component
public class TraceExecutor implements Executor {

    private final ExecutorService executor;

    public TraceExecutor() {
        this.executor = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors() * 2,
                new TraceThreadFactory()
        );
    }

    public TraceExecutor(int poolSize) {
        this.executor = Executors.newFixedThreadPool(poolSize, new TraceThreadFactory());
    }

    @Override
    public void execute(Runnable command) {
        // 捕获当前线程的 MDC 上下文
        Map<String, String> contextMap = MDC.getCopyOfContextMap();

        executor.execute(() -> {
            try {
                // 在新线程中恢复 MDC 上下文
                if (contextMap != null) {
                    MDC.setContextMap(contextMap);
                }
                command.run();
            } finally {
                // 清理 MDC
                MDC.clear();
            }
        });
    }

    /**
     * 获取底层 ExecutorService
     */
    public ExecutorService getExecutorService() {
        return executor;
    }

    /**
     * 优雅关闭
     */
    public void shutdown() {
        executor.shutdown();
    }

    /**
     * 自定义线程工厂，设置线程名和守护线程
     */
    private static class TraceThreadFactory implements ThreadFactory {

        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix;

        TraceThreadFactory() {
            this.namePrefix = "trace-exec-";
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, namePrefix + threadNumber.getAndIncrement());
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            return t;
        }
    }
}