package com.semple.manager.base.vo.req;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/5 17:44
 * @description: 钱包添加历史订单查询参数
 */
@Data
public class TransactionWalletDetailsReqVo {

    /**
     * 钱包ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    /**
     * 资金账户ID
     */
    private String fundAccountId;

    /**
     * 充值返点信息
     */
    private List<TransactionDetailsPointReqVo> pointReqVoList;

}
