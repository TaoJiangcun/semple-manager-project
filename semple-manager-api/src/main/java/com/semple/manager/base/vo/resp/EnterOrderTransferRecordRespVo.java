package com.semple.manager.base.vo.resp;

import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/1/7 14:29
 * @description: 转账记录
 */
@Data
public class EnterOrderTransferRecordRespVo {

    /**
     * uuid
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 交易时间
     */
    private String transactionTime;

    /**
     * 交易类型
     * 1：充值（代理商账户转账到客户广告账户）
     * 2：退款（客户广告账户转账到代理商账户）
     * 3：转账（客户广告账户A转账到客户广告账户B）
     */
    private String type;

    /**
     * 转出账户名称
     */
    private String payAccountName;

    /**
     * 转出账户ID
     */
    private String payAccountId;

    /**
     * 转入账户名称
     */
    private String receiveAccountName;

    /**
     * 转入账户ID
     */
    private String receiveAccountId;

    /**
     * 交易金额（单位：元）
     */
    private String amount;

    /**
     * 资金类型 {link OceanTransferCapitalTypeEnum}
     */
    private String capitalType;

    /**
     * 所属客户
     */
    private String custName;
    private String custId;

    /**
     * 负责人
     */
    private String responName;
    private String responDept;

    /**
     * 交易状态 {link OceanTransferStatusEnum}
     */
    private String transferStatus;

    /**
     * 代理商
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    /**
     * 打款账户id+收款账户id
     */
    private String targetAccountId;

    /**
     * 交易凭证
     */
    private String payVoucher;

    /**
     * 交易编号
     */
    private String transNo;

    private String userId;

    /**
     * 广告账户名称（不区分转入转出场景）
     */
    private String accountId;
    /**
     * 广告账户id（不区分转入转出场景）
     */
    private String accountName;

    /**
     * 转入账户id
     */
    private String tranInAdvId;
    private String tranInAdvName;

    /**
     * 转出账户id
     */
    private String tranOutAdvId;
    private String tranOutAdvName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 交易明细
     */
    private List<EnterOrderTransactionDetailsRespVo> children;
}
