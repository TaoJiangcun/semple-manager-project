package com.semple.manager.report.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName CustomerPayRecord
 * @Description 客户打款记录
 * @Author aofaming
 * @Date 2024/8/2 14:44
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer_pay_record")
public class CustomerPayRecord extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //所属客户id
    private String custId;

    //打款账户名称
    private String payAcctName;

    //打款账户账号
    private String payAcctNo;


    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;


    //打款金额
    private BigDecimal payAmount;

    //备款账户
    private String reserveFundId;

    //到账时间
    private Date receivedTime;

    //流水号
    private String serialNum;

    //审批状态
    private String approvalStatus;

    //类型
    private String recordType;

    //认领状态
    private String claimStatus;

    //认领人
    private String claimBy;

    //认领时间
    private Date claimTime;

    //打款截图
    private String payScreenshot;

    //收款账户银行余额
    private BigDecimal collectBankBalance;

    @Version
    private Integer version;
}
