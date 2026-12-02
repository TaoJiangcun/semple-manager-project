package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/2/19 9:52
 * @description: 红字发票类型
 */
@AllArgsConstructor
@Getter
public enum InvoiceRedTypeEnum {
    SPECIAL("special", "增值税专用发票"),
    NORMAL("normal", "增值税普通发票"),
    ELECTRONIC("electronic", "增值税电子专用发票"),
    SPECIAL_ELECTRONIC("special_electronic", "增值税电子普通发票"),
    TOLL("toll", "增值税电子普通发票"),
    ROLL("roll", "增值税电子普通发票"),
    FULLY_DIGITALIZED_SPECIAL_ELECTRONIC("fully_digitalized_special_electronic", "增值税电子普通发票"),
    FULLY_DIGITALIZED_NORMAL_ELECTRONIC("fully_digitalized_normal_electronic", "增值税电子普通发票");

    private final String code;
    private final String value;
}
