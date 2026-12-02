package com.semple.manager.utils.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TransferSourceEnum {


    AUTO(1,"自动交易"),
    MANUAL(2,"手动交易");

    private final int status;
    private final String msg;
}
