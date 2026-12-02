package com.semple.manager.utils.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @filename ExcelColumn
 * @description excel自定义注解
 * @autor aofaming
 * @date 2023/5/23 9:59
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelColumn {

	/**
	 * 位于表格的第几列
	 */
	int value();

	/**
	 * 表头字段名称 用于校验表头
	 */
	String title() default "";

}
