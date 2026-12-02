package com.semple.manager.hotmaterialderive.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @filename DataPermission
 * @description 数据权限控制
 * @author aofaming
 * @date 2023/12/4 16:56
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataPermission {


    /**
     * 部门别名
     */
    String alias() default "";


    /***
     * 字段
     * @return
     */
    String filed() default "";


    /***
     * 根据客户字段过滤 客户字段名
     * @return
     */
    String filter() default "`cust_id`";


    /***
     * 根据客户过滤，客户表表名
     * @return
     */
    String tableName() default "`customer_info`";


}
