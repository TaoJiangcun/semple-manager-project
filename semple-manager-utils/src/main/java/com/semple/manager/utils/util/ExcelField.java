package com.semple.manager.utils.util;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @filename ExcelField
 * @description
 * @autor aofaming
 * @date 2023/8/23 16:06
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelField {
	String value(); // 表头名称
}
