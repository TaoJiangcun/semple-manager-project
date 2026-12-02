package com.semple.manager.base.bean.ocean;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName TransferTotalBean
 * @Description 转账总表bean
 * @Author aofaming
 * @Date 2024/5/11 11:35
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferTotalBean {


    /**
     * 主键
     */
    private Integer id;

    /**
     * 转账总金额
     */
    private BigDecimal amount;


    /**
     * 请求幂等id
     */
    private String bizRequestNo;

    /**
     * 转账状态
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;


    /**
     * 用户id
     */
    private String userId;



    /**
     * 交易redis key
     */
    private String transferRedisKey;


    /**
     * 账户类型 qianchuan, ad
     */
    private String accountType;


    /**
     * 账户类型 semple,youjiaze
     */
    private String agent;


    /**
     * 转账状态
     */
    private String transferStatus;


    /**
     * 转账单号
     */
    private String transferSerial;


    /**
     * 转账完成时间
     */
    private String transferCreateDatetime;


    /**
     * 转账完成时间
     */
    private String transferFinishTime;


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
