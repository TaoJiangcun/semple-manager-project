package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2026/1/14 9:49
 * @description: 商机操作类型
 */
@AllArgsConstructor
@Getter
public enum CustFollowUpOperationTypeEnum {

    OPEN(1,"开户"),
    PAY(2,"充值"),
    COST(3,"消耗");

    private Integer type;
    private String msg;
}
