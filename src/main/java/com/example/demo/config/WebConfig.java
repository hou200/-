package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;

/**
 * Web 配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(    // 排除不需要拦截的路径
                        "/sys/user/login",      // 登录接口
                        "/sys/user/register",   // 注册接口
                        "/sys/user/test",       // 测试接口
                        "/sys/user/db-test",    // 数据库测试接口
                        "/sys/user/simple-test", // 简单测试接口
                        "/sys/user/redis-test",  // Redis测试接口
                        "/sys/user/redis-view",  // Redis查看接口
                        "/sys/user/redis-add-test", // Redis添加测试接口
                        "/sys/user/check-username", // 检查用户名接口
                        "/sys/user/check-email",   // 检查邮箱接口
                        "/sys/user/current-user",  // 获取当前用户信息接口
                        "/sys/user/profile",       // 更新个人信息接口
                        "/sys/user/change-password", // 修改密码接口
                        "/sys/user/borrow-stats",  // 获取借阅统计接口
                        "/sys/book/latest",        // 获取最新图书接口
                        "/sys/book/all",           // 获取所有图书接口
                        "/sys/book/borrowed",      // 获取已借阅图书接口
                        "/sys/book/search",        // 搜索图书接口
                        "/sys/book/my-records/**", // 获取我的借阅记录接口
                        "/sys/book/all-records/**", // 获取所有借阅记录接口
                        "/sys/book/test-cors",     // CORS测试接口
                        "/test/**",                // 测试接口
                        "/error"                   // 错误页面
                );
    }


}
