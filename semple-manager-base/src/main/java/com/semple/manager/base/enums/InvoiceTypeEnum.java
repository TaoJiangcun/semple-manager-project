package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname InvoiceTypeEnum
 * @date 2024-11-15 16:32
 * @description TODO
 */
@AllArgsConstructor
@Getter
public enum InvoiceTypeEnum {
    INVOICE_TYPE_TAX(1, "增值税专用发票"),
    INVOICE_TYPE_GENERAL(2, "增值税普通发票"),
    INVOICE_TYPE_ELECTRONIC(3, "增值税电子专用发票"),
    INVOICE_TYPE_VATE(4, "增值税电子普通发票");
    private final int code;

    private final String value;

    public static InvoiceTypeEnum getByCode(Integer code) {
        for (InvoiceTypeEnum value : InvoiceTypeEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
