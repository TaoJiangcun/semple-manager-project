package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2025/2/25 16:10
 * @description: 巨量-查询转账单详情
 */
@Data
public class QueryTargetRecordRespVo {

    /**
     * 转账单号（公共数据）
     */
    private String transferSerial;

    /**
     * 转账创建时间 （公共数据）
     */
    private String transferFinishTime;

    /**
     * 转出方账户id
     */
    private String transOutAccountID;

    /**
     * 转入方账户id
     */
    private String transInAccountID;

    /**
     * 转账金额(单位：元)
     */
    private BigDecimal transferAmount;

    /**
     * 转账总状态 {link OceanTransferStatusEnum}
     */
    private String transferStatus;

    /**
     * 资金账户id，仅用在转账场景，没查到充值记录的时候，计算充值记录信息需要指定资金账户id
     */
    private String fundAccountId;
}
