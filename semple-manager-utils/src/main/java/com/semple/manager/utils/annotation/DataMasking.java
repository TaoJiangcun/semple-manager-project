package com.semple.manager.utils.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.semple.manager.utils.enums.DataMaskingType;
import com.semple.manager.utils.util.DataMaskingSerializerUtil;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * packageName com.semple.manager.utils.annotation
 *
 * @author feilong
 * @version JDK 8
 * @interface DataMasking
 * @date 2024/8/31
 * @description 数据脱敏
 */
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@Target(ElementType.FIELD)
@JsonSerialize(using = DataMaskingSerializerUtil.class)
public @interface DataMasking {
    DataMaskingType value() default DataMaskingType.NONE;
}
