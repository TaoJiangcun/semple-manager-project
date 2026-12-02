package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EffectiveModeEnum {
    IMMEDIATE_EFFECTIVE("IMMEDIATE_EFFECTIVE","立即生效"),
    TIME_EFFECTIVE("TIME_EFFECTIVE","时间生效");
    private String code;
    private String name;
}
