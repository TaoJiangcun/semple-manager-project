package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname AdvancesCollectionTypeEnum
 * @date 2024-11-20 16:37
 * @description 垫款回款方式类型
 */
@AllArgsConstructor
@Getter
public enum AdvancesCollectionTypeEnum {
    DEFAULT(1, "截止到上"),
    SPECIFIED(2, "截止到应回款时间");
    private Integer code;
    private String value;

    public static AdvancesCollectionTypeEnum getByCode(Integer code) {
        for (AdvancesCollectionTypeEnum value : AdvancesCollectionTypeEnum.values()) {
            if (ObjectUtil.equal(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
