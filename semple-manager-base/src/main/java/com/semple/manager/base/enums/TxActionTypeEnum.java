package com.semple.manager.base.enums;


import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TxActionTypeEnum {
    SUSPEND(2, "封停"),
    TEMPORARY_FREEZE(3, "有期冻结"),
    PERMANENT_FREEZE(4, "永久冻结"),
    PROHIBIT_NEW_AD_CREATION(6, "禁止新广告创建"),
    WARNING(7, "警告"),
    WITHDRAW(8, "清退");
    private final int code;
    private final String value;

    public static TxActionTypeEnum getByCode(Integer code) {
        for (TxActionTypeEnum value : TxActionTypeEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
