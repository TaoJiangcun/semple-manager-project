package com.semple.manager.base.enums;

/**
 * @author longfei
 * @classname AdvancesReturnTimeType
 * @date 2024-10-14 13:39
 * @description TODO
 */

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AdvancesReturnTimeTypeEnum {
    DAY(1,"每日"),
    WEEK(2,"每周"),
    MONTH(3,"每月"),
    CUSTOM(4,"指定天数");
    private Integer code;
    private String value;
}
