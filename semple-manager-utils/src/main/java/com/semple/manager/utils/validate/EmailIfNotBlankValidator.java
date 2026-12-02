package com.semple.manager.utils.validate;

import com.semple.manager.utils.annotation.EmailIfNotBlank;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


/**
 * packageName com.semple.manager.utils.validate
 *
 * @author feilong
 * @version JDK 8
 * @className EmailIfNotBlankValidator
 * @date 2024/7/5
 * @description 邮箱不为空时校验邮箱格式
 */

public class EmailIfNotBlankValidator implements ConstraintValidator<EmailIfNotBlank, String> {
    @Override
    public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
        if (email == null || email.trim().isEmpty()){
            return true;
        }

        return email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\\\.[a-zA-Z]{2,}$");
    }
}
