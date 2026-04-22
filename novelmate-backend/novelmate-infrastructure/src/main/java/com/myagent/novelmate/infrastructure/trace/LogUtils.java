package com.myagent.novelmate.infrastructure.trace;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.function.Supplier;

/**
 * 业务日志工具类
 * <p>
 * 提供便捷的业务日志记录方法，自动携带链路 sessionId。
 * 支持延迟计算日志消息（lambda）以提升性能。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
public final class LogUtils {

    private LogUtils() {
    }

    /**
     * 获取业务日志 Logger
     */
    public static Logger getBizLogger() {
        return LoggerFactory.getLogger("BIZ_LOG");
    }

    /**
     * 获取访问日志 Logger
     */
    public static Logger getAccessLogger() {
        return LoggerFactory.getLogger("ACCESS_LOG");
    }

    /**
     * 获取指定类的 Logger
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    // ==================== 业务日志方法 ====================

    /**
     * 记录业务操作日志
     */
    public static void bizInfo(String operation, String detail) {
        getBizLogger().info("[{}] {}", operation, detail);
    }

    /**
     * 记录业务操作日志（带参数）
     */
    public static void bizInfo(String operation, String format, Object... args) {
        getBizLogger().info("[{}] {}", operation, String.format(format.replace("{}", "%s"), args));
    }

    /**
     * 记录业务警告日志
     */
    public static void bizWarn(String operation, String detail) {
        getBizLogger().warn("[{}] {}", operation, detail);
    }

    /**
     * 记录业务错误日志
     */
    public static void bizError(String operation, String detail) {
        getBizLogger().error("[{}] {}", operation, detail);
    }

    /**
     * 记录业务错误日志（带异常）
     */
    public static void bizError(String operation, String detail, Throwable e) {
        getBizLogger().error("[{}] {}", operation, detail, e);
    }

    // ==================== 访问日志方法 ====================

    /**
     * 记录 API 访问日志
     */
    public static void accessLog(String method, String path, int status, long duration) {
        getAccessLogger().info("{} {} - status={} duration={}ms", method, path, status, duration);
    }

    /**
     * 记录 API 访问日志（带用户信息）
     */
    public static void accessLog(String method, String path, String userId, int status, long duration) {
        getAccessLogger().info("{} {} - user={} status={} duration={}ms", method, path, userId, status, duration);
    }

    // ==================== 链路追踪方法 ====================

    /**
     * 获取当前 sessionId
     */
    public static String getCurrentSessionId() {
        return MDC.get(TraceFilter.SESSION_ID_KEY);
    }

    /**
     * 手动设置 sessionId（用于异步场景）
     */
    public static void setSessionId(String sessionId) {
        MDC.put(TraceFilter.SESSION_ID_KEY, sessionId);
    }

    /**
     * 清除当前 sessionId
     */
    public static void clearSessionId() {
        MDC.remove(TraceFilter.SESSION_ID_KEY);
    }

    // ==================== 性能优化：延迟计算 ====================

    /**
     * 延迟计算日志消息
     */
    public static void debugLazy(Logger logger, Supplier<String> messageSupplier) {
        if (logger.isDebugEnabled()) {
            logger.debug(messageSupplier.get());
        }
    }

    /**
     * 延迟计算日志消息
     */
    public static void infoLazy(Logger logger, Supplier<String> messageSupplier) {
        if (logger.isInfoEnabled()) {
            logger.info(messageSupplier.get());
        }
    }

    /**
     * 延迟计算日志消息
     */
    public static void warnLazy(Logger logger, Supplier<String> messageSupplier) {
        if (logger.isWarnEnabled()) {
            logger.warn(messageSupplier.get());
        }
    }

    /**
     * 延迟计算日志消息
     */
    public static void errorLazy(Logger logger, Supplier<String> messageSupplier) {
        if (logger.isErrorEnabled()) {
            logger.error(messageSupplier.get());
        }
    }
}