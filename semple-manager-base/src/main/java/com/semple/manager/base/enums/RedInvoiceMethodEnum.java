package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author feilong
 * @date 2025年05月27日 16:16
 * @description
 */
@AllArgsConstructor
@Getter
public enum RedInvoiceMethodEnum {
    CUSTOMER(1, "客户开票"),
    COMPANY(2, "公司开票");
    private final int code;
    private final String value;

    public static RedInvoiceMethodEnum getByCode(Integer code) {
        for (RedInvoiceMethodEnum value : RedInvoiceMethodEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
