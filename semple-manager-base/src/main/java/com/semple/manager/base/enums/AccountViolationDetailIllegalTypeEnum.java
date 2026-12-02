package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author feilong
 * @date 2025年06月13日 16:43
 * @description
 */
@AllArgsConstructor
@Getter
public enum AccountViolationDetailIllegalTypeEnum {
    GENERAL_VIOLATION("GENERAL", 1),
    MINOR_VIOLATION("MINOR",  1),
    ONECLASS_VIOLATION("ONECLASS",2),
    SERIOUS_VIOLATION("SERIOUS",  2),
    CRITICAL_VIOLATION("CRITICAL",  2),
    TWOTHREECLASS_VIOLATION("TWOTHREECLASS",  1);

    private final String code;
    private final int value;

    public static AccountViolationDetailIllegalTypeEnum getByCode(String code) {
        for (AccountViolationDetailIllegalTypeEnum value : AccountViolationDetailIllegalTypeEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
