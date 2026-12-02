package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerTagEnum {
    OCEAN(1,"巨量"),
    XHS(2,"小红书"),
    KS(3,"快手"),
    TX(4,"腾讯");
    private Integer code;
    private String value;

    public static CustomerTagEnum getByCode(Integer code) {
        for (CustomerTagEnum value : CustomerTagEnum.values()) {
            if (value.code.equals( code)) {
                return value;
            }
        }
        return null;
    }
}
