package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName XhsGroupMessageTypeEnum
 * @Author feilong
 * @Date 2026/3/31 14:43
 * @Description 小红书群消息类型枚举
 */
@AllArgsConstructor
@Getter
public enum XhsGroupMessageTypeEnum {
    BIND_GROUP(1, "成功绑定群聊"),
    KOS(2,"发送口令");
    private Integer code;
    private String value;

    public static XhsGroupMessageTypeEnum getByCode(Integer code) {
        for (XhsGroupMessageTypeEnum value : XhsGroupMessageTypeEnum.values()) {
            if (ObjectUtil.equal(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
