package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/4/22 14:35
 * @description: 导出来源分类
 */

@Getter
@AllArgsConstructor
public enum ExportSourceTypeEnum {

    OCEAN(1, "巨量"),
    RED(2, "小红书"),
    TX(3, "腾讯广告");

    private final Integer type;
    private final String msg;

    public static ExportSourceTypeEnum getByType(Integer type) {
        for (ExportSourceTypeEnum value : ExportSourceTypeEnum.values()) {
            if (ObjectUtil.equal(value.type, type)) {
                return value;
            }
        }
        return null;
    }

}
