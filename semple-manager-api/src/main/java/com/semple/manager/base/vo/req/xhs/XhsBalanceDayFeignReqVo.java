package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2026/1/5 15:13
 * @description: 小红书代理商账户相关信息
 */
@Data
public class XhsBalanceDayFeignReqVo {

    /**
     * 代理商账户ID
     */
    private Long agentId;

    /**
     * 代理商名称
     */
    private String agentName;

    /**
     * 小红书appid (用来获取token)
     */
    private String appid;

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 代理商vsellerId
     */
    private String virtualSellerId;

    /**
     * 账户id (请求小红书接口时的user_id（代理商主账户id）)
     */
    private String acctId;
}
