package com.semple.manager.hotmaterialderive.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER,ElementType.METHOD})
public @interface PreAuthorize {



    /***
     * 权限标识
     * @author aofaming
     * @date 2024/7/18 18:24
       
       * @return String 
     */
    String prems() default "";


}
