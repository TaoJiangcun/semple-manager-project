package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TxIllegalLevelEnum {
    LEVEL_ONE(10, "一级"),
    LEVEL_TWO(20, "二级"),
    LEVEL_THREE(30, "三级"),
    LEVEL_FOUR(40, "四级");
    private final int code;
    private final String value;

    public static TxIllegalLevelEnum getByCode(Integer code) {
        for (TxIllegalLevelEnum value : TxIllegalLevelEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
