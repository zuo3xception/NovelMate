package com.myagent.novelmate.infrastructure.trace;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * API 访问日志拦截器
 * <p>
 * 记录每个 API 请求的详细信息，包括请求路径、参数、响应状态和耗时。
 * 自动携带链路 sessionId 用于追踪。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Component
public class AccessLogInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger("ACCESS_LOG");
    private static final String START_TIME_ATTR = "startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 记录请求开始时间
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());

        // 记录请求开始
        String sessionId = TraceContext.getSessionId();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        String clientIp = getClientIp(request);

        log.info(">>> REQUEST START: [{}] {} {}{} from {}",
                sessionId, method, uri,
                queryString != null ? "?" + queryString : "",
                clientIp);

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) throws Exception {
        // 可以在这里记录处理后的信息
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                  Object handler, Exception ex) throws Exception {
        // 计算请求耗时
        Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;

        String sessionId = TraceContext.getSessionId();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();

        // 记录请求完成
        if (ex != null) {
            log.error("<<< REQUEST ERROR: [{}] {} {} - status={} duration={}ms exception={}",
                    sessionId, method, uri, status, duration, ex.getMessage());
        } else if (status >= 400) {
            log.warn("<<< REQUEST FAIL: [{}] {} {} - status={} duration={}ms",
                    sessionId, method, uri, status, duration);
        } else {
            log.info("<<< REQUEST DONE: [{}] {} {} - status={} duration={}ms",
                    sessionId, method, uri, status, duration);
        }
    }

    /**
     * 获取客户端真实 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}