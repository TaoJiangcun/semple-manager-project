package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName ApproveMatchFailRecord
 * @Description 打款审核匹配失败记录
 * @Author aofaming
 * @Date 2024/8/2 15:47
 * @Version 1.0
 */
@Data
public class ApprovalMatchFailRecord extends BaseEntity {


    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long approvalId;


    //打款账户名称
    private String payAcctName;

    //打款账户账号
    private String payAcctNo;

    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;

    //收款账户账号
    private BigDecimal payAmount;

    //到账时间
    private String receivedTime;
}
