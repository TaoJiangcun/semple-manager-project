package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/1/6 11:53
 * @description: 小红书账户余额feign返回
 */
@Data
public class XhsBalanceDayReqVo {

    /**
     * 子账户余额列表
     */
    private List<AccountBlance> AccountBlanceList;

    /**
     * 代理商余额列表
     */
    private List<AgentBlance> AgentBlanceList;


    /**
     * 子账户余额
     */
    @Data
    public static class AccountBlance{
        /**
         * 子账户ID
         */
        private String subAdvertiserId;

        /**
         * 子账户名称
         */
        private String subAdvertiserName;

        /**
         * 投放账户ID
         */
        private String campaignAccountId;

        /**
         * 账户余额
         */
        private BigDecimal balance;

        /**
         * 代理商ID
         */
        private Long agentId;

        /**
         * 公司ID
         */
        private Long corporateId;
    }

    /**
     * 代理商余额
     */
    @Data
    public static class AgentBlance{
        /**
         * 代理商ID
         */
        private Long agentId;

        /**
         * 代理商名称
         */
        private String agentName;

        /**
         * 账户余额
         */
        private BigDecimal balance;

        /**
         * 公司ID
         */
        private Long corporateId;
    }
}
