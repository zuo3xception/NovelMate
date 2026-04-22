package com.myagent.novelmate.infrastructure.trace;

import org.slf4j.MDC;

import java.util.Map;
import java.util.concurrent.Callable;

/**
 * 链路追踪上下文工具类
 * <p>
 * 提供链路追踪信息的获取、设置和传递功能。
 * 支持异步任务时的链路传递。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
public final class TraceContext {

    private TraceContext() {
    }

    /**
     * 获取当前链路 sessionId
     */
    public static String getSessionId() {
        return MDC.get(TraceFilter.SESSION_ID_KEY);
    }

    /**
     * 设置链路 sessionId
     */
    public static void setSessionId(String sessionId) {
        if (sessionId != null && !sessionId.isBlank()) {
            MDC.put(TraceFilter.SESSION_ID_KEY, sessionId);
        }
    }

    /**
     * 清除链路上下文
     */
    public static void clear() {
        MDC.remove(TraceFilter.SESSION_ID_KEY);
    }

    /**
     * 获取当前 MDC 的快照（用于异步任务传递）
     */
    public static Map<String, String> getCopyOfContextMap() {
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return contextMap != null ? contextMap : Map.of();
    }

    /**
     * 设置 MDC 上下文（用于异步任务恢复）
     */
    public static void setContextMap(Map<String, String> contextMap) {
        if (contextMap != null && !contextMap.isEmpty()) {
            MDC.setContextMap(contextMap);
        }
    }

    /**
     * 包装 Runnable，使其在执行时携带当前链路上下文
     */
    public static Runnable wrapRunnable(Runnable task) {
        Map<String, String> contextMap = getCopyOfContextMap();
        return () -> {
            try {
                setContextMap(contextMap);
                task.run();
            } finally {
                clear();
            }
        };
    }

    /**
     * 包装 Callable，使其在执行时携带当前链路上下文
     */
    public static <T> Callable<T> wrapCallable(Callable<T> task) {
        Map<String, String> contextMap = getCopyOfContextMap();
        return () -> {
            try {
                setContextMap(contextMap);
                return task.call();
            } finally {
                clear();
            }
        };
    }

    /**
     * 在指定链路上下文中执行任务
     */
    public static void runWithContext(String sessionId, Runnable task) {
        String originalSessionId = getSessionId();
        try {
            setSessionId(sessionId);
            task.run();
        } finally {
            if (originalSessionId != null) {
                setSessionId(originalSessionId);
            } else {
                clear();
            }
        }
    }

    /**
     * 在指定链路上下文中执行任务并返回结果
     */
    public static <T> T callWithContext(String sessionId, java.util.function.Supplier<T> task) {
        String originalSessionId = getSessionId();
        try {
            setSessionId(sessionId);
            return task.get();
        } finally {
            if (originalSessionId != null) {
                setSessionId(originalSessionId);
            } else {
                clear();
            }
        }
    }
}