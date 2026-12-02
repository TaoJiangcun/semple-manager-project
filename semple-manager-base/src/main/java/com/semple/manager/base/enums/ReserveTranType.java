package com.semple.manager.base.enums;

import cn.hutool.core.util.ObjectUtil;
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
    COMPANY_PAY("COMPANYPAY","我司打款"),
    ADV_RECHARGE("ADVRECHARGE","账户充值"),
    REFUND_RESERVE("REFUNDRESERVE","退备款"),

    REFUND_CASH("REFUNDCASH","退现金"),
    TRANS_RESERVE("TRANSRESERVE","转账退回"),
    TRANS_SUPPLY("TRANSRESUPPLY","转账补差"),

    WALLET_RECHARGE("WALLETRECHARGE","钱包充值"),

    MANUAL_INCRE("MANUALINCRE","手动加款"),

    MANUAL_REDUCE("MANUALREDUCE","手动减款"),

    WALLET_REFUND("WALLETREFUND","钱包退款"),

    FREEZE("FREEZE", "资金冻结"),
    DEDUCT("DEDUCT", "资金扣除"),
    THAW("THAW", "资金解冻"),

//    REFUND_CASH_FREEZE("REFUNDCASHFREEZE", "退现金（冻结）"),
//    REFUND_CASH_DEDUCT("REFUNDCASHDEDUCT", "退现金（扣除）"),
//    REFUND_CASH_THAW("REFUNDCASHTHAW", "退现金（解冻）"),
//
//    MANUAL_REDUCE_FREEZE("MANUALREDUCEFREEZE", "手动减款（冻结）"),
//    MANUAL_REDUCE_DEDUCT("MANUALREDUCEDEDUCT", "手动减款（扣除）"),
//    MANUAL_REDUCE_THAW("MANUALREDUCETHAW", "手动减款（解冻）"),

    PRIVATE_INCRE("PRIVATEINCRE","对私加款"),

    PRIVATE_REDUCE("PRIVATEREDUCE","对私减款"),

    PUBLIC_REDUCE("PUBLICREDUCE","对公减款"),

    RETURN_INCRE("RETURNINCRE","后返加款"),

    REMOVE_ORDER("REMOVEORDER","删除订单"),
    DK_REFUND("DKREFUND","端口退款"),
    DK_COMPANY_REFUND("DKCOMPANYREFUND","端口退款我司");

    private String code;
    private String name;

    public static ReserveTranType getByCode(String code) {
        for (ReserveTranType value : ReserveTranType.values()) {
            if (ObjectUtil.equal(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }
}
