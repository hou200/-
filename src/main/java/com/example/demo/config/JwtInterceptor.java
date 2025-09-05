package com.example.demo.config;

import com.example.demo.utils.JwtUtil;
import com.example.demo.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisUtil redisUtil;
    
    // 不需要JWT验证的路径
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/sys/user/login",
            "/sys/user/register", 
            "/error"
    );
    
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        // 放行OPTIONS请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        // 检查是否是排除路径
        String requestURI = request.getRequestURI();
        for (String excludePath : EXCLUDE_PATHS) {
            if (requestURI.equals(excludePath)) {
                return true; // 放行排除路径
            }
        }
        
        // 获取请求头中的token
        String token = request.getHeader("Authorization");
        
        // 如果请求头中没有token，尝试从请求参数中获取
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }
        
        // 如果还是没有token，返回未授权错误
        if (token == null || token.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未提供访问令牌\"}");
            return false;
        }
        
        // 移除Bearer前缀（如果存在）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        try {
            // 验证token
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"无效的访问令牌\"}");
                return false;
            }
            
            // 检查token是否过期
            if (jwtUtil.isTokenExpired(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"访问令牌已过期\"}");
                return false;
            }
            
            // 检查Redis中是否存在该token
            String redisKey = "token:" + username;
            Object storedToken = redisUtil.get(redisKey);
            if (storedToken == null || !token.equals(storedToken.toString())) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"访问令牌已失效\"}");
                return false;
            }
            
            // 将用户信息存储到request中，供后续使用
            request.setAttribute("username", username);
            request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
            
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"访问令牌验证失败\"}");
            return false;
        }
    }
}
