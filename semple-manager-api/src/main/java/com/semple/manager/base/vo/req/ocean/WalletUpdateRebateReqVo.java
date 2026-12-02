package com.semple.manager.base.vo.req.ocean;

import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/12/12 16:35
 * @description:
 */
@Data
public class WalletUpdateRebateReqVo {

    /**
     * 公司ID
     */
    private Long corporateId;

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 钱包名称
     */
    private String walletName;

    /**
     * ID
     */
    private Long id;

    /**
     * 客户id
     */
    private String custId;

}
