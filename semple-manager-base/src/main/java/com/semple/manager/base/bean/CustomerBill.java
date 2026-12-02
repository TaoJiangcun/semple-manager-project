package com.semple.manager.base.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/***
 * 客户账单
 * @author aofaming
 * @date 2025/11/11
 * @description
 */
@Data
public class CustomerBill extends BaseEntity {


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //交易内容
    private String tranContent;

    //转出账户id
    private String tranOutId;

    //转出账户名称
    private String tranOutName;

    //转入账户id
    private String tranInId;

    //转入账户名称
    private String tranInName;

    //交易金额
    private BigDecimal tranAmount;

    //实付金额
    private BigDecimal truthAmount;

    //交易编号
    private String tranNo;


    private String tranId;

    //所属客户
    private String custId;

    //资金账户
    private String reserveFundId;

    //交易时间
    private Date tranTime;

    //交易类型code
    private String tranCode;

    //平台id
    private String platformId;
}
