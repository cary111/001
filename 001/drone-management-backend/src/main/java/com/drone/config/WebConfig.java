package com.drone.config;

import com.drone.interceptor.LoggingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类
 *
 * @Configuration: 标记为配置类，Spring 会自动扫描并加载
 * 实现 WebMvcConfigurer: 自定义 Spring MVC 的配置
 *
 * 功能：
 * 1. 配置跨域请求（CORS）
 * 2. 注册拦截器
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 日志拦截器实例
    private final LoggingInterceptor loggingInterceptor;

    /**
     * 构造函数注入拦截器
     */
    public WebConfig(LoggingInterceptor loggingInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
    }

    /**
     * 注册拦截器
     * 配置拦截器的拦截路径
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 将日志拦截器注册到 /api/** 路径
        registry.addInterceptor(loggingInterceptor)
                .addPathPatterns("/api/**");
    }

    /**
     * 配置跨域资源共享（CORS）
     * 允许前端应用跨域访问后端 API
     *
     * 为什么需要 CORS？
     * 由于前后端分离部署（前端 3000 端口，后端 8080 端口）
     * 浏览器出于安全考虑，默认禁止跨域请求
     * 配置 CORS 后，允许指定来源的跨域请求
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                // 允许的来源（前端服务器地址），* 表示允许所有（生产环境应指定具体域名）
                .allowedOrigins("*")
                // 允许的 HTTP 方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许的请求头
                .allowedHeaders("*")
                // 是否允许携带凭证（cookies）
                .allowCredentials(true)
                // 预检请求（OPTIONS）的缓存时间（秒）
                .maxAge(3600);
    }
}