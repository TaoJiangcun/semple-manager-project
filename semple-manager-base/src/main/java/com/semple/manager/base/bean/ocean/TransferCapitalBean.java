package com.semple.manager.base.bean.ocean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName TransferCapitalRecordBean
 * @Description 转账资金类型bean
 * @Author aofaming
 * @Date 2024/5/11 11:24
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferCapitalBean {


    /**
     * 主键
     */
    private Integer id;

    /**
     * 转账交易明细id
     */
    private Integer transId;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 资金类型
     */
    private String capitalType;

    /**
     * 转账状态
     */
    private String transferStatus;


    /**
     * 失败原因
     */
    private String failReason;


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
