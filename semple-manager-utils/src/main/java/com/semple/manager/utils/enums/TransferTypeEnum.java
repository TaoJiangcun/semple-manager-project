package com.semple.manager.utils.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName TransferTypeEnum
 * @Description TODO
 * @Author aofaming
 * @Date 2024/6/14 17:21
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum TransferTypeEnum {

    RECHARGE(1, "充值", "ADD_MONEY"),
    REFUND(2, "退款", "REFUND_MONEY"),
    TRANS(3, "转账", "MUTUAL_TRANSFER"),
    QUERY_WALLET_BALANCE(4, "查询钱包余额", "QUERY_WALLET_BALANCE");

    private int type;

    private String name;

    private String code;

    public static TransferTypeEnum getByName(String name) {
        for (TransferTypeEnum value : TransferTypeEnum.values()) {
            if (ObjectUtil.equals(value.name, name)) {
                return value;
            }
        }
        return null;
    }

    public static TransferTypeEnum getByType(int type) {
        for (TransferTypeEnum value : TransferTypeEnum.values()) {
            if (ObjectUtil.equals(value.type, type)) {
                return value;
            }
        }
        return null;
    }

    public static TransferTypeEnum getByCode(String code) {
        for (TransferTypeEnum value : TransferTypeEnum.values()) {
            if (ObjectUtil.equals(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
