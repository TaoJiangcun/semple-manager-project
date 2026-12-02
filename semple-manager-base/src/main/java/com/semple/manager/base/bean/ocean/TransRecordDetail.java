package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.enums.TransferTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName TransRecordDetail
 * @Description 转账交易明细表
 * @Author aofaming
 * @Date 2024/8/22 15:02
 * @Version 1.0
 */
@Data
public class TransRecordDetail extends BaseEntity implements Serializable {


    //字典项ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    //所属客户
    private String custId;

    //广告账户id
    private Long advertiserId;

    //广告账户名称
    private String advertiserName;

    //系统标签
    private String systemTagName;

    //系统标签id
    private Long systemTagId;

    //账户分类名称
    private String acctTypeName;


    private Long acctTypeId;

    //备款账户
    private String customerReserveName;

    //备款账户id
    private String customerReserveId;

    //行业分类
    private String industryClassName;


    private Long industryClassId;

    //代理商
    private String agentName;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //营销平台
    private String platformName;

    //金额
    private BigDecimal amount;

    //返点后金额
    private BigDecimal rebateAmount;

    //返点政策
    private BigDecimal rebatePolicy;

    //返点类型
    private String rebateTypeName;

    //交易编号
    private String transNo;

    //关联充值id
    private String  tranOutId;

    //交易id
    private String tranId;

    /**
     * 交易类型 {@link TransferTypeEnum} 详情记录只有充值和退款，没有转账
     */
    private Integer tranType;


    //交易时间
    private Date tranTime;
}
