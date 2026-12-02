package com.semple.common.core.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CapitalType {


    CREDIT_BIDDING("CREDIT_BIDDING","授信竞价"),

    CREDIT_BRAND("CREDIT_BRAND","授信品牌"),


    CREDIT_GENERAL("CREDIT_GENERAL","授信通用"),

    PREPAY_BIDDING("PREPAY_BIDDING","预付竞价"),


    PREPAY_BRAND("PREPAY_BRAND","预付品牌"),

    PREPAY_GENERAL("PREPAY_GENERAL","预付通用");


    public static String getNameByCode(String code) {
        for (CapitalType value : CapitalType.values()) {
            if (value.code.equals(code)) {
                return value.name;
            }
        }
        return null;
    }

    private final String code;

    private final String name;
}
