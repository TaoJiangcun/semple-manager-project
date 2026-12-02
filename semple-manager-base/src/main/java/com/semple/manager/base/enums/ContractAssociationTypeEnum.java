package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContractAssociationTypeEnum {

    CONTRACT_ASSOCIATION(1, "关联合同"),
    CONTRACT_REPORT(2, "报备合同");

    private Integer code;
    private String value;

    public static ContractAssociationTypeEnum getByCode(Integer code) {
        for (ContractAssociationTypeEnum value : ContractAssociationTypeEnum.values()) {
            if (value.code.equals( code)) {
                return value;
            }
        }
        return null;
    }
}
