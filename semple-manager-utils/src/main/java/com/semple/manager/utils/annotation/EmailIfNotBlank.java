package com.semple.manager.utils.annotation;

import com.semple.manager.utils.validate.EmailIfNotBlankValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;


/**
 * packageName com.semple.manager.utils.annotation
 *
 * @author feilong
 * @version JDK 8
 * @interface EmailIfNotBlank
 * @date 2024/7/5
 * @description 邮箱不为空时校验邮箱格式
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = EmailIfNotBlankValidator.class)
public @interface EmailIfNotBlank {

    String message() default "邮箱格式不正确";

    Class<?>[] groups() default {};

    Class<? extends Payload> []payload() default {};
}
