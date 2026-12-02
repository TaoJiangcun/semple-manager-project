package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/6/17 15:53
 * @description: 广告账户账户类型统计
 */
@Data
public class AdvertiserAcctTypeRespVO {

    /**
     * 账户分类类型ID {link AcctTypeClassInfo#getId()}
     */
    private Long acctTypeClassId;

    /**
     * 账户分类类型名称 {link AcctTypeClassInfo#getName()}
     */
    private String acctTypeClassName;

    /**
     * 账户分类类型名称 {link AcctTypeInfo#getAcctId()}
     */
    private Long acctId;

    /**
     * 代理商id
     */
    private Long agentId;

    /**
     * 数量
     */
    private Long num;
}
