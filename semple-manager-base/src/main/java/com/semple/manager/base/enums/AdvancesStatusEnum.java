package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname AdvancesStatusEnum
 * @date 2024-10-14 10:10
 * @description TODO
 */
@Getter
@AllArgsConstructor
public enum AdvancesStatusEnum {
    IN_EFFECT(1,"生效中"),
    OVERDUE(2,"已逾期"),
    INVAILID(3,"已失效"),
    COMPLETED(4,"已完成"),
    PENDING(5,"待生效");

    private Integer code;
    private String value;

    public static AdvancesStatusEnum getByCode(Integer code) {
        for (AdvancesStatusEnum value : AdvancesStatusEnum.values()) {
            if (ObjectUtil.equal(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
