package com.semple.common.core.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum XhsReportTypeEnum {

    SPU_CUST_REPORT("spuCustReport","单spu单客户报表"),
    TOTAL_CONSUMPTION_REPORT("totalConsumptionReport","总消耗表报表");


    private String type;

    private String desc;
}
