package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2026/1/13 10:25
 * @description: 客户跟进状态
 */
@Getter
@AllArgsConstructor
public enum CustfollowStatusEnum {

    START(1,"初步建联"),
    OPEN(4,"已开户"),
    PAY(5,"已充值"),
    COST(7,"已消耗");

    private Integer code;
    private String msg;

    public static CustfollowStatusEnum getByCode(Integer code) {
        for (CustfollowStatusEnum value : CustfollowStatusEnum.values()) {
            if (ObjectUtil.equal(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
