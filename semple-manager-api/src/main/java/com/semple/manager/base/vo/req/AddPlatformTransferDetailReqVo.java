package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName AddPlatformTransferDetailReqVo
 * @Description 添加平台交易明细请求vo
 * @Author aofaming
 * @Date 2024/5/17 17:25
 * @Version 1.0
 */
@Data
public class AddPlatformTransferDetailReqVo implements Serializable {


    /**
     * 主键id
     */
    private String id;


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
}
