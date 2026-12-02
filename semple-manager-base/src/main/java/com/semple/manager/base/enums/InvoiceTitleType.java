package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname InvoiceTitleTyp
 * @date 2024-11-15 16:55
 * @description TODO
 */
@AllArgsConstructor
@Getter
public enum InvoiceTitleType {
    CORPORATE(1, "企业"),
    PERSONAL(2, "个人");
    private final int code;
    private final String value;

    public static InvoiceTitleType getByCode(Integer code) {
        for (InvoiceTitleType value : InvoiceTitleType.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
