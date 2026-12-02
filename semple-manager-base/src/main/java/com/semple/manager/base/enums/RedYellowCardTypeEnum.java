package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 红黄牌扣罚类型及其展示名称。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Getter
@AllArgsConstructor
public enum RedYellowCardTypeEnum {

    /**
     * 红牌。
     */
    RED_CARD(1, "红牌"),
    /**
     * 黄牌。
     */
    YELLOW_CARD(2, "黄牌"),
    /**
     * 0.75张黄牌。
     */
    HALF_YELLOW_CARD(3, "0.75张黄牌");

    /**
     * 红黄牌类型编码。
     */
    private final Integer code;
    /**
     * 红黄牌类型的展示名称。
     */
    private final String value;

    /**
     * 根据类型编码查找红黄牌类型。
     *
     * @param code 红黄牌类型编码
     * @return 匹配的红黄牌类型；编码不存在时返回 null
     */
    public static RedYellowCardTypeEnum getByCode(Integer code) {
        for (RedYellowCardTypeEnum value : RedYellowCardTypeEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
