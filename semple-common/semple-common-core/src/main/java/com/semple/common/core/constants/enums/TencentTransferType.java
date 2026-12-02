package com.semple.common.core.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TencentTransferType {


    AGENCY_TO_ADVERTISER("AGENCY_TO_ADVERTISER", "代理商转广告主"),

    ADVERTISER_TO_AGENCY("ADVERTISER_TO_AGENCY", "广告主转代理商"),

    AGENCY_TO_SUB_ADVERTISER ("AGENCY_TO_SUB_ADVERTISER", "一代服务商转账给二代服务商的子客账户"),

    SUB_ADVERTISER_TO_AGENCY("SUB_ADVERTISER_TO_AGENCY", "二代服务商的子客账户转账给一代服务商"),


    AGENCY_TO_SUB_AGENCY("AGENCY_TO_SUB_AGENCY", "一代服务商转账给二代服务商"),


    SUB_AGENCY_TO_AGENCY("SUB_AGENCY_TO_AGENCY", "二代服务商转账给一代服务商"),

    AGENCY_TO_WALLET("AGENCY_TO_WALLET", "代理商转账给钱包"),

    WALLET_TO_AGENCY("WALLET_TO_AGENCY", "钱包转账给代理商");

    private String value;

    private String desc;
}
