package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zengzhewen
 * @date 2025/5/8 11:52
 * @description: 小红书app服务场景
 */
@AllArgsConstructor
@Getter
public enum XhsAppSceneEnum {

    SPOTLIGHT("XHS_SPOTLIGHT", "聚光"),
    DANDELION("XHS_DANDELION", "蒲公英"),
    PRIVATE_MESSAGE("XHS_PRIVATE_MESSAGE", "私信3方"),
    WIND("XHS_WIND", "乘风");

    private final String type;
    private final String msg;

    public static XhsAppSceneEnum getByType(String type) {
        for (XhsAppSceneEnum value : XhsAppSceneEnum.values()) {
            if (ObjectUtil.equal(value.getType(), type)) {
                return value;
            }
        }
        return null;
    }
}
