package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author feilong
 * @date 2025年05月27日 16:16
 * @description 蓝票开票方式
 */
@AllArgsConstructor
@Getter
public enum BlueInvoiceMethodEnum {
    CUSTOMER(1, "私对公"),
    COMPANY(2, "公对公");
    private final int code;
    private final String value;

    public static BlueInvoiceMethodEnum getByCode(Integer code) {
        for (BlueInvoiceMethodEnum value : BlueInvoiceMethodEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
