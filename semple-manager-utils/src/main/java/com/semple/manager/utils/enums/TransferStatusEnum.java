package com.semple.manager.utils.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName TransferStatusEnum
 * @Description 交易状态
 * @Author aofaming
 * @Date 2024/5/22 11:39
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum TransferStatusEnum {

    WAIT(0,"待处理"),
    SUCCESS(1,"交易成功"),
    FAIL(2,"交易失败"),
    TRANSFER_ING(3,"交易中"),
    TRANSFER_PART(4,"交易部分成功，部分失败"),
    WARN_WAIT(5,"预警待处理");

    private final int status;
    private final String msg;

    public static TransferStatusEnum getByStatus(int status) {
        for (TransferStatusEnum value : TransferStatusEnum.values()) {
            if (value.status == status) {
                return value;
            }
        }
        return null;
    }
}
