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
public enum BlueInvoicePaymentTypeEnum {
    OTHERS_ON_BEHALF(1, "他人代付"),
    LEGAL_ENTITY_PAYMENT(2, "法人打款");
    private final int code;
    private final String value;

    public static BlueInvoicePaymentTypeEnum getByCode(Integer code) {
        for (BlueInvoicePaymentTypeEnum value : BlueInvoicePaymentTypeEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
