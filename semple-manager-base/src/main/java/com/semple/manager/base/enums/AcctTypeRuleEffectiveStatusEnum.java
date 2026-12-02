package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname EffectiveStatusEnum
 * @date 2024-10-31 11:16
 * @description 生效状态枚举
 */
@Getter
@AllArgsConstructor
public enum AcctTypeRuleEffectiveStatusEnum {
    PENDING_EFFECTIVE("PENDING_EFFECTIVE","待生效"),
    IN_EFFECTIVE("IN_EFFECTIVE","生效中"),
    EXPIRED_EFFECTIVE("EXPIRED_EFFECTIVE","已失效"),
    PENDING_ACTIVATION("PENDING_ACTIVATION","待开启");


    private String code;
    private String name;
}
