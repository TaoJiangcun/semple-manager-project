package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author longfei
 * @classname ApprovalStatusEnum
 * @date 2024-10-12 16:08
 * @description TODO
 */
@Getter
@AllArgsConstructor
public enum ApprovalStatusEnum {
    PENDING_APPROVAL("PENDING_APPROVAL","审批中"),
    REJECTED_APPROVAL("REJECTED_APPROVAL","已拒绝"),
    APPROVED_APPROVAL("APPROVED_APPROVAL","已同意"),
    CANCELED_APPROVAL("CANCELED_APPROVAL","已撤回"),
    DELETED_APPROVAL("REVERTED_APPROVAL","通过已撤销"),
    OVERTIME_CLOSE_APPROVAL("OVERTIME_CLOSE_APPROVAL","超时关闭"),
    OVERTIME_RECOVER_APPROVAL("OVERTIME_RECOVER_APPROVAL","超时恢复");


    private String code;
    private String value;

    public static ApprovalStatusEnum getByCode(String code) {
        for (ApprovalStatusEnum value : ApprovalStatusEnum.values()) {
            if (ObjectUtil.equal(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
