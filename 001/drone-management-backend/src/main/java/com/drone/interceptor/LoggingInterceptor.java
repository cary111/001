package com.drone.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 日志拦截器
 *
 * @Component: 将此类注册为 Spring Bean
 * 实现 HandlerInterceptor: Spring MVC 拦截器接口
 *
 * 功能：
 * - 在请求处理前打印请求日志
 * - 记录请求方法、路径、参数、来源 IP 等信息
 * - 方便开发调试和问题排查
 *
 * 配置位置：WebConfig.java
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    /**
     * 前置处理方法
     * 在 Controller 处理请求之前执行
     *
     * @param request  HTTP 请求对象
     * @param response HTTP 响应对象
     * @param handler  匹配的处理器（Controller 方法）
     * @return true 继续执行，false 阻止请求继续
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 打印请求开始标记
        log.info("===== 请求开始 =====");

        // 记录请求方法（GET/POST/PUT/DELETE）
        log.info("请求方法: {}", request.getMethod());

        // 记录请求路径（如：/api/drones/page）
        log.info("请求路径: {}", request.getRequestURI());

        // 记录查询参数（如：pageNum=1&pageSize=10）
        log.info("查询参数: {}", request.getQueryString());

        // 记录请求来源 IP（支持代理场景）
        log.info("请求来源IP: {}", getClientIp(request));

        // 记录浏览器标识
        log.info("User-Agent: {}", request.getHeader("User-Agent"));

        // 打印请求结束标记
        log.info("===== 请求结束 =====");

        // 返回 true，继续处理请求
        return true;
    }

    /**
     * 获取客户端真实 IP 地址
     *
     * 为什么需要这个方法？
     * - 服务器前可能有 Nginx/Apache 代理
     * - 直接通过 request.getRemoteAddr() 获取的可能是代理 IP
     * - 需要从请求头中获取真实客户端 IP
     *
     * @param request HTTP 请求对象
     * @return 客户端真实 IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        // 优先从 X-Forwarded-For 头获取（反向代理场景）
        String ip = request.getHeader("X-Forwarded-For");

        // 依次尝试获取代理头
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }

        // 如果都获取不到，使用原始地址
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        return ip;
    }
}