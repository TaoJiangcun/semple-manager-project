package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/4 16:52
 * @description: 查询钱包转账单
 */
@Data
public class QueryTargetWalletRecordRespVo {

    /**
     * 转账单号（公共数据）
     */
    private String transferSerial;

    /**
     * 转账方向(以目标账户视角确定) （公共数据）
     * 可选值: TRANSFER_IN:转入  TRANSFER_OUT:转出
     */
    private String transferDirection;

    /**
     * 转账创建时间 （公共数据）
     */
    private String transferCreateTime;

    /**
     * 大钱包id
     */
    private Long mainWalletId;

    /**
     * 小钱包id
     */
    private Long subWalletId;

    /**
     * 转账金额(单位：分)
     */
    private BigDecimal transferAmount;

    /**
     * 钱包间转账状态 {link OceanTransferStatusEnum}
     */
    private String transferStatus;

    /**
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 转账资金类型列表
     */
    private List<TransferCapital> transferCapitalRecordList;

}
