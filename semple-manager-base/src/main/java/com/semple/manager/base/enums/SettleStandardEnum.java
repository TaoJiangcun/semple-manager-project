package com.semple.manager.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SettleStandardEnum {


    GRANT("1","赠款"),
    NOT_GRANT("2","非赠款"),
    ALL("3","赠款+非赠款");

    private String type;

    private String name;


    public static SettleStandardEnum getByType(String type) {
        for (SettleStandardEnum value : SettleStandardEnum.values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }

    public static String getNameByType(String type) {
        for (SettleStandardEnum value : SettleStandardEnum.values()) {
            if (value.getType().equals(type)) {
                return value.getName();
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        for (SettleStandardEnum value : SettleStandardEnum.values()) {
            if (value.getName().equals(name)) {
                return value.getType();
            }
        }
        return null;
    }
}
