package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:19
 * @description: 小红书_转账资金类型
 */
@Getter
@AllArgsConstructor
public enum XhsTransferCapitalTypeEnum {

    CASH("cash","现金"),
    CREDIT("CREDIT","授信"),
    COMPENSATION_RETURN("COMPENSATION_RETURN","赔付返货");

    private String type;
    private String name;

    public static XhsTransferCapitalTypeEnum getByType(String type) {
        for (XhsTransferCapitalTypeEnum value : XhsTransferCapitalTypeEnum.values()) {
            if (ObjectUtil.equals(value.type, type)) {
                return value;
            }
        }
        return null;
    }

    public static XhsTransferCapitalTypeEnum getByName(String name) {
        for (XhsTransferCapitalTypeEnum value : XhsTransferCapitalTypeEnum.values()) {
            if (ObjectUtil.equals(value.name, name)) {
                return value;
            }
        }
        return null;
    }
}
