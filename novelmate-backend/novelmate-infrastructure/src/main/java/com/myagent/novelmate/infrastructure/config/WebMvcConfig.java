package com.myagent.novelmate.infrastructure.config;

import com.myagent.novelmate.infrastructure.trace.AccessLogInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * <p>
 * 注册拦截器和配置路径匹配。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AccessLogInterceptor accessLogInterceptor;

    public WebMvcConfig(AccessLogInterceptor accessLogInterceptor) {
        this.accessLogInterceptor = accessLogInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册访问日志拦截器，拦截所有 API 请求
        registry.addInterceptor(accessLogInterceptor)
                .addPathPatterns("/api/**")
                .order(2); // 在 TraceFilter 之后执行
    }
}