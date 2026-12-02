package com.semple.manager.base.vo.req.xhs;

import com.semple.manager.base.vo.req.TransactionDetailsPointReqVo;
import lombok.Data;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/4/9 17:01
 * @description: 添加历史订单查询参数
 */
@Data
public class XhsTransactionDetailsReqVo {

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
    private List<TransactionDetailsPointReqVo> pointReqVoList;

}
