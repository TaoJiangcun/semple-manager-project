package com.semple.manager.feign.config;

import com.alibaba.ttl.TransmittableThreadLocal;
import org.springframework.web.context.request.RequestAttributes;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 支持线程继承的RequestContextHolder包装器
 * 解决子线程无法获取父线程RequestAttributes的问题
 */
public class InheritableRequestContextHolder {

    private static final TransmittableThreadLocal<Deque<RequestAttributes>> REQUEST_ATTRIBUTES_HOLDER =
            new TransmittableThreadLocal<>();

    /**
     * 设置请求上下文
     */
    public static void setRequestAttributes(RequestAttributes attributes) {
        if (attributes == null) {
            return;
        }
        Deque<RequestAttributes> deque = REQUEST_ATTRIBUTES_HOLDER.get();
        if (deque == null) {
            deque = new ArrayDeque<>();
        }
        deque.push(attributes);
        REQUEST_ATTRIBUTES_HOLDER.set(deque);
    }

    /**
     * 获取当前线程的请求上下文
     */
    public static RequestAttributes getRequestAttributes() {
        Deque<RequestAttributes> deque = REQUEST_ATTRIBUTES_HOLDER.get();
        if (deque == null || deque.isEmpty()) {
            return null;
        }
        return deque.peek();
    }

    /**
     * 清除当前线程的请求上下文
     */
    public static void clearRequestAttributes() {
        Deque<RequestAttributes> deque = REQUEST_ATTRIBUTES_HOLDER.get();
        if (deque != null && !deque.isEmpty()) {
            deque.pop();
        }
        if (deque == null || deque.isEmpty()) {
            REQUEST_ATTRIBUTES_HOLDER.remove();
        }
    }
}