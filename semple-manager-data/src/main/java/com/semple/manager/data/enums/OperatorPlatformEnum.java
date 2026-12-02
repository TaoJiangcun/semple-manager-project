package com.semple.manager.data.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OperatorPlatformEnum {

    OPERATOR_PLATFORM_UNKNOWN("OPERATOR_PLATFORM_UNKNOWN","未知"),
    OPERATOR_PLATFORM_MARKETING_API("OPERATOR_PLATFORM_MARKETING_API","API"),
    OPERATOR_PLATFORM_ADQ("OPERATOR_PLATFORM_ADQ","投放管理平台"),
    OPERATOR_PLATFORM_AUDIT("OPERATOR_PLATFORM_AUDIT","审核系统"),
    OPERATOR_PLATFORM_MINISITE("OPERATOR_PLATFORM_MINISITE","小程序"),
    OPERATOR_PLATFORM_SMART_ENGINE("OPERATOR_PLATFORM_SMART_ENGINE","智能投手"),
    OPERATOR_PLATFORM_SEARCH_EDITOR("OPERATOR_PLATFORM_SEARCH_EDITOR","管家"),
    OPERATOR_PLATFORM_MARKETING_ASSET("OPERATOR_PLATFORM_MARKETING_ASSET","产品库");




    private   String code;

    private String des;



    public static String getDes(String code) {
        for (OperatorPlatformEnum value : OperatorPlatformEnum.values()) {
            if (code.equals(value.code)) {
                return value.des;
            }
        }
        return null;
    }
}
