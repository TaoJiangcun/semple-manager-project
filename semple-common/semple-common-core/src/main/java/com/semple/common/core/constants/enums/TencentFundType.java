package com.semple.common.core.constants.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TencentFundType {


    FUND_TYPE_CASH("FUND_TYPE_CASH","现金账户"),
    FUND_TYPE_GIFT("FUND_TYPE_GIFT","赠送账户"),
    FUND_TYPE_SHARED("FUND_TYPE_SHARED","分成账户"),
    FUND_TYPE_CASH_COST("FUND_TYPE_CASH_COST","预存账户");

    private String value;


    private String desc;

}
