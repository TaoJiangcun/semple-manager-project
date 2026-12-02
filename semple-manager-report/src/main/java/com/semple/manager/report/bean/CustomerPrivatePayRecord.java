package com.semple.manager.report.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName CustomerPrivatePayRecord
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/24 19:02
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer_private_pay_record")
public class CustomerPrivatePayRecord extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    //所属客户id
    private String custId;

    /**
     * 打款账号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payAcctId;

    //打款账户名称
    private String payAcctName;

    //打款账户账号
    private String payAcctNo;

    /**
     * 收款账号
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long receiptId;

    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;

    //打款金额
    private BigDecimal payAmount;

    //补充金额
    private BigDecimal extraAmount;

    //补充原因
    private String reason;

    //备款账户
    private String reserveFundId;

    //到账时间
    private Date receivedTime;

    //认领人
    private String claimBy;

    //认领时间
    private Date claimTime;

    //审批状态 (1:待审核 2:已审核 3:已驳回)
    private Integer approvalStatus;

    //打款截图
    private String payScreenshot;

    /**
     * 驳回原因
     */
    private String rejectReason;
}
