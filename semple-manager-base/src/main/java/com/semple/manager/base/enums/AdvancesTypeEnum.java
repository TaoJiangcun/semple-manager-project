package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname AdvancesTypeEnum
 * @date 2024-10-14 10:27
 * @description 垫款类型
 */
@AllArgsConstructor
@Getter
public enum AdvancesTypeEnum {
    AMOUNT(1,"金额垫款"),
    LOOP(2,"循环垫款"),
    TEMPORARY(3, "临时垫款");
    private Integer code;
    private String value;
}
