package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TxComplaintStatusEnum {
    AUDIT_PENDING("AUDIT_PENDING", "待审核"),
    AUDIT_REJECT("AUDIT_REJECT", "审核拒绝"),
    AUDIT_PASS("AUDIT_PASS", "审核通过");
    private final String code;
    private final String value;

    public static TxComplaintStatusEnum getByCode(String code) {
        for (TxComplaintStatusEnum value : TxComplaintStatusEnum.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
