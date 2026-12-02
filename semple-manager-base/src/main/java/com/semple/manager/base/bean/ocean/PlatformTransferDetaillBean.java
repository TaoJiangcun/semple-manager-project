package com.semple.manager.base.bean.ocean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName PlatformTransferDetaillBean
 * @Description 平台交易表明细
 * @Author aofaming
 * @Date 2024/5/17 16:47
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformTransferDetaillBean {


    /**
     * 主键
     */
    private String  id;



    /**
     * 平台转账交易id
     */
    private String platformTranId;


    /**
     * 转出或者退款关联id
     */
    private String tranOutId;

    /**
     * 备款账户id
     */
    private String reserveFundId;


    /**
     * 返点前金额
     */
    private BigDecimal preReturnAmount;

    /**
     * 返点后金额
     */
    private BigDecimal postReturnAmount;

    /**
     * 返点
     */
    private BigDecimal returnPoint;

    /**
     * 返点类型
     */
    private String  returnPointType;

    /***
     * 创建人
     */
    private String creater;

    /***
     * 更新人
     */
    private String updater;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 记录状态 0 不可用，1 可用
     */
    private String status;


}
