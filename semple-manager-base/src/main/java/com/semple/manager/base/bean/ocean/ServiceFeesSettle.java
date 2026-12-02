package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/***
 * @description: 服务费结算
 * @author: aofaming
 * @date: 2025-08-06 14:05:07
 */
@Data
public class ServiceFeesSettle extends BaseEntity{


    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**结算开始时间**/
    private Date settleStartTime;

    /**结算结束时间**/
    private Date settleEndTime;

    /**计算方式 1 服务费，2 消耗+服务费**/
    private String calculateType;

    /**所属客户**/
    private String custId;

    /**服务费总额**/
    private BigDecimal totalAmount;

    /**资金账户id**/
    private String customerReserveId;

    /***审批状态**/
    private String approvalStatus;

    /**提交人**/
    private String  submitPerson;

    /**提交审批时间**/
    private Date submitTime;

    //审批人
    private String approvalPerson;

    //审批时间
    private Date approvalTime;

    /**是否是草稿 0 不是  1 是**/
    private String isDraft;

    /**添加类型 1 手动添加， 2 导入 是**/
    private String addAdvType;

    /**备注**/
    private String remark;
}
