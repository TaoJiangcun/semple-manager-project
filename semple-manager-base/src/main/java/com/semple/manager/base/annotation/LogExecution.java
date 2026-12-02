package com.semple.manager.base.annotation;

import com.semple.manager.base.enums.ModifyTypeEnum;
import com.semple.manager.utils.util.GlobalConstant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author zengzhewen
 * @date 2025/5/27 13:50
 * @description: 记录日志注解
 * 使用注意：
 * 1、注解只能作用在service的方法中，且该service必须继承IService，拥有baseMapper属性
 * 2、方法只能有一个参数对象，不然会识别出多个，不知道在哪个参数对象里取值
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME) // 运行时有效
public @interface LogExecution {

    ModifyTypeEnum typeEnum();

    /**
     * 修改数据的唯一字段
     * @return
     */
    String idField() default "id";

    /**
     * 营销平台（不传默认巨量）
     * @return
     */
    String platformId() default GlobalConstant.PLATFORM_OCEAN_ID;
}
