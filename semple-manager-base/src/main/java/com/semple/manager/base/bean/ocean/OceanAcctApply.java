package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName OceanAcctApply
 * @Description 巨量开户申请表
 * @Author aofaming
 * @Date 2024/6/28 10:14
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OceanAcctApply extends BaseEntity implements Serializable {


    //id
    @TableId(type = IdType.AUTO)
    private Long id;

    //审批人id
    private String approvaler;

    //审批状态
    private String approvalStatus;

    //所属客户
    private String custId;


    //开户媒介
    private String mediumId;

    //代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    //账户分类
    private Long acctTypeId;

    //系统标签
    private Long systemTagId;

    //开户主体
    private String acctSubject;

    //店铺id
    private String shopId;

    //店铺id
    private String shopName;

    //对公验证方式
    private String publicValidateMethod;

    //开户行业
    private String acctIndustry;

    //投放内容
    private String putContent;

    //法人电话
    private String legalPersonPhone;

    //开户邮件
    private String acctEmail;

    //备注
    private String remark;
}
