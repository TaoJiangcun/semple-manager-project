package com.semple.common.core.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName ReserveTranType
 * @Description TODO
 * @Author aofaming
 * @Date 2024/7/26 18:38
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum ReserveTranType {


    INIT("INIT","初始化"),
    MANUAL("MANUAL","人工修改"),
    MANUAL_UPDATE_ADVANCE("MANUALADVANCE","人工修改垫款"),
    CUST_PAY("CUSTPAY","客户打款"),
    ADV_RECHARGE("ADVRECHARGE","账户充值"),
    REFUND_RESERVE("REFUNDRESERVE","退备款"),

    REFUND_CASH("REFUNDCASH","退现金"),
    TRANS_RESERVE("TRANSRESERVE","转账退回"),
    TRANS_SUPPLY("TRANSRESUPPLY","转账补差"),

    WALLET_RECHARGE("WALLETRECHARGE","钱包充值"),

    MANUAL_INCRE("MANUALINCRE","手动加款"),

    MANUAL_REDUCE("MANUALREDUCE","手动减款"),

    WALLET_REFUND("WALLETREFUND","钱包退款");

    private String code;
    private String name;
}
