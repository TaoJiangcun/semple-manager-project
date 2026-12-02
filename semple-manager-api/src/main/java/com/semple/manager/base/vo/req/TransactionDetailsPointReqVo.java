package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/1/9 19:21
 * @description: 返点信息
 */
@Data
public class TransactionDetailsPointReqVo {
    /**
     * 返点类型
     */
    //private Integer rebateType;

    /**
     * 返点类型名称
     */
    private String rebateTypeName;

    /**
     * 返点政策
     */
    private String rebatePoint;

    /**
     * 后返政策
     */
    private String rebateAfterPolicy;

    /**
     * 金额
     */
    private String amount;


    //============查询补录信息时用===========
    /**
     * 实付金额
     */
    private String paymentAmount;

    /**
     * 资金账户ID
     */
    private String fundAccountId;

    /**
     * 资金账户名称
     */
    private String fundAccount;


    //============提交订单补录时用，参数转换===========
    /**
     * 广告账户ID
     * 提交补单补录时用，参数转换
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 钱包ID
     * 提交钱包补单补录时用，参数转换
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;
}
