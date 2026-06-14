package com.drone;

import org.apache.shiro.spring.boot.autoconfigure.ShiroAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 无人机管理系统启动类
 * 包含 Spring Boot 应用的主入口方法
 *
 * @SpringBootApplication: Spring Boot 应用的核心注解
 *   - @Configuration: 定义配置类
 *   - @EnableAutoConfiguration: 启用自动配置
 *   - @ComponentScan: 扫描组件（Controller、Service 等）
 *
 * exclude: 排除 Shiro 安全框架的自动配置
 *   因为项目暂时不使用权限认证功能，所以排除 Shiro 自动配置
 */
@SpringBootApplication(exclude = ShiroAutoConfiguration.class)

/**
 * MyBatis Mapper 接口扫描配置
 * 指定要扫描的 Mapper 接口所在包路径
 * Spring 会自动创建这些接口的实现类并注册为 Bean
 */
@MapperScan("com.drone.mapper")
public class DroneApplication {

    /**
     * Spring Boot 应用启动入口
     *
     * @param args 命令行参数
     *
     * 启动过程：
     * 1. SpringApplication.run() 创建 Spring 应用上下文
     * 2. 自动扫描并注册 @Component、@Service、@Controller 等注解的类
     * 3. 读取 application.yml 配置
     * 4. 初始化数据库连接
     * 5. 启动内嵌的 Web 服务器（Tomcat）
     * 6. 应用启动完成，监听 8080 端口
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用
        SpringApplication.run(DroneApplication.class, args);
    }
}