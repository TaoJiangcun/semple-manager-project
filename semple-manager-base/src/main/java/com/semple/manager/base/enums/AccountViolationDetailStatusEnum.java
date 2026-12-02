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
public enum AccountViolationDetailStatusEnum {
    VALID("VALID", 1),
    ONAPPEAL("ONAPPEAL",  2),
    FAILAPPEAL("FAILAPPEAL",3),
    APPEAL("APPEAL",  4),
    REJECT("TIMEOUT",  5);

    private final String code;
    private final int value;

    public static AccountViolationDetailStatusEnum getByCode(String code) {
        for (AccountViolationDetailStatusEnum value : AccountViolationDetailStatusEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
