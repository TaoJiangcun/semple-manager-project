package com.semple.manager.feign.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 请求上下文过滤器
 * 将请求上下文设置到可继承的ThreadLocal中
 */
@Component
class CustomRequestContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // 将当前请求的RequestAttributes保存到可继承的ThreadLocal中
        InheritableRequestContextHolder.setRequestAttributes(
            RequestContextHolder.getRequestAttributes()
        );
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            // 清理上下文
            InheritableRequestContextHolder.clearRequestAttributes();
        }
    }
}