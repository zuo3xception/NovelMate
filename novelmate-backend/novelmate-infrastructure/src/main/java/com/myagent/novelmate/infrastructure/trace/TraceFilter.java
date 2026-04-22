package com.myagent.novelmate.infrastructure.trace;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * 链路追踪过滤器
 * <p>
 * 为每个请求生成唯一的 sessionId，用于追踪整个请求链路的日志。
 * sessionId 会放入 MDC (Mapped Diagnostic Context) 中，供日志框架使用。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Component
@Order(1)
public class TraceFilter extends OncePerRequestFilter {

    /**
     * MDC 中的 sessionId 键名
     */
    public static final String SESSION_ID_KEY = "sessionId";

    /**
     * 请求头中的链路 ID 名称（用于跨服务传递）
     */
    public static final String TRACE_HEADER = "X-Trace-Id";

    /**
     * 响应头中的链路 ID 名称
     */
    public static final String TRACE_RESPONSE_HEADER = "X-Session-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String sessionId = null;

        try {
            // 1. 尝试从请求头获取上游传递的 traceId
            sessionId = request.getHeader(TRACE_HEADER);

            // 2. 如果没有，生成新的 sessionId
            if (sessionId == null || sessionId.isBlank()) {
                sessionId = generateSessionId();
            }

            // 3. 放入 MDC 供日志使用
            MDC.put(SESSION_ID_KEY, sessionId);

            // 4. 设置响应头，方便客户端追踪
            response.setHeader(TRACE_RESPONSE_HEADER, sessionId);

            // 5. 如果有上游 traceId，也保存到 request attribute
            request.setAttribute(SESSION_ID_KEY, sessionId);

            // 6. 继续执行过滤器链
            filterChain.doFilter(request, response);

        } finally {
            // 7. 清理 MDC，防止内存泄漏
            MDC.remove(SESSION_ID_KEY);
        }
    }

    /**
     * 生成唯一的 sessionId
     * 格式: 时间戳(13位) + 随机数(8位) = 21位
     */
    private String generateSessionId() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return System.currentTimeMillis() + "-" + uuid.substring(0, 8);
    }

    /**
     * 获取当前请求的 sessionId
     * 可在非请求线程中使用
     */
    public static String getCurrentSessionId() {
        return MDC.get(SESSION_ID_KEY);
    }

    /**
     * 设置当前线程的 sessionId
     * 用于异步任务等场景
     */
    public static void setSessionId(String sessionId) {
        if (sessionId != null) {
            MDC.put(SESSION_ID_KEY, sessionId);
        }
    }

    /**
     * 清除当前线程的 sessionId
     */
    public static void clearSessionId() {
        MDC.remove(SESSION_ID_KEY);
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }
}