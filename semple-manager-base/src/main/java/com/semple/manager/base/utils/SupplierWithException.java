package com.semple.manager.base.utils;

/**
 * @author zengzhewen
 * @date 2025/6/9 15:34
 * @description: 函数接口
 */
@FunctionalInterface
public interface SupplierWithException<T> {
    T get() throws InterruptedException;
}
