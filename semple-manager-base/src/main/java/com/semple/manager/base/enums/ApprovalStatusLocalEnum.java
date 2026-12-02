package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author feilong
 * @date 2025年07月30日 11:11
 * @description 自研平台审批状态枚举
 */
@Getter
@AllArgsConstructor
public enum ApprovalStatusLocalEnum {
    PENDING(1,"审批中"),
    REJECTED(2,"已拒绝"),
    APPROVED(3,"已同意");

    private Integer code;
    private String value;

    public static ApprovalStatusLocalEnum getByCode(Integer code) {
        for (ApprovalStatusLocalEnum value : ApprovalStatusLocalEnum.values()) {
            if (value.code.equals( code)) {
                return value;
            }
        }
        return null;
    }
}
