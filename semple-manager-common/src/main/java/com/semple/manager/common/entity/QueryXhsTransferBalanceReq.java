package com.semple.manager.common.entity;

import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/8/26 10:05
 * @description: 查询小红书余额
 */
@Data
public class QueryXhsTransferBalanceReq {

    /**
     * 代理商id
     */
    private Long agentId;

    /**
     * token
     */
    private String token;

    /**
     * 代理商vsellerId
     */
    private String virtualSellerId;

    /**
     * 子账户id
     */
    private List<String> subAdvertiserId;
}
