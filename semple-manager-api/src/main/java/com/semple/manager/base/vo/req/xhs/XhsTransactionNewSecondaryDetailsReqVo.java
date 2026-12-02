package com.semple.manager.base.vo.req.xhs;

import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2026/5/6 13:57
 * @description:
 */
@Data
public class XhsTransactionNewSecondaryDetailsReqVo {

    /**
     * 广告账户ID
     */
    private String advertiserId;

    /**
     * 资金账户ID
     */
    private String fundAccountId;

    /**
     * 充值返点信息
     */
    private List<XhsTransactionDetailsPointReqVo> pointReqVoList;
}
