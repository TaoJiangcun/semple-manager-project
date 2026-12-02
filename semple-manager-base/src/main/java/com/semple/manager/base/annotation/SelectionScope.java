package com.semple.manager.base.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/***
 * 下拉框数据权限
 * @author aofaming
 * @date 2024/9/9 15:21
   * @param null

 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER,ElementType.METHOD})
public @interface SelectionScope {


    /***
     * 权限标识
     * @author aofaming
     * @date 2024/7/18 18:24

     * @return String
     */
    String prems() default "";
}
