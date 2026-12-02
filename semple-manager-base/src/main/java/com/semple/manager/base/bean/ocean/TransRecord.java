package com.semple.manager.base.bean.ocean;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import com.semple.manager.utils.enums.TransferTypeEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName TransRecord
 * @Description 转账交易记录表
 * @Author aofaming
 * @Date 2024/8/22 15:02
 * @Version 1.0
 */
@Data
public class TransRecord extends BaseEntity implements Serializable {


    private String id;

    //所属客户
    private String custId;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //账户类型Name
    private String acctTypeName;

    //账户类型id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    /**
     * 实际的代理商id，调用巨量接口 代理商id传这个
     */
    private String acctId;

    //交易编号
    private String transNo;

    //交易凭证
    private String tranVoucher;

    //转账资金类型
    private String tranCapitalType;

    //交易金额
    private BigDecimal amount;

    //返点后金额
    private BigDecimal rebateAmount;

    /**
     * 广告账户实付金额
     */
    private BigDecimal truthAmount;

    // 剩余金额
    private BigDecimal remainAmount;

    //返点政策
    private BigDecimal rebatePolicy;

    //返点类型
    private String rebateTypeName;

    //备款账户id
    private String customerReserveId;

    //转入账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInAdvId;

    //转入账户名称
    private String tranInAdvName;

    //转出账户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutAdvId;

    //转出账户名称
    private String tranOutAdvName;

    /**
     * 交易类型 {@link TransferTypeEnum}
     */
    private Integer tranType;

    //交易时间
    private Date tranTime;

    //交易状态 1.交易成功 2.交易失败 3.交易中 4 交易部分成功，部分失败
    private Integer tranStatus;

    //失败原因
    private String reason;

    /**
     * 订单类型 1:自动交易 2:手动补录
     */
    private Integer orderType;

    /**
     * 是否改变资金（1：改变  0：不改变）
     */
    private Integer changeReserve;

    /**
     * 扣除资金备注
     */
    private String deductFundRemark;
}
