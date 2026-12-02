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
 * @ClassName TransferTransaBean
 * @Description 转账交易明细bean
 * @Author aofaming
 * @Date 2024/5/11 11:35
 * @Version 1.0
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferTransaBean {


    /**
     * 主键
     */
    private Integer  id;

    /**
     * 转出Id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranOutAccountId;

    /**
     * 转入id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long tranInAccountId;

    /**
     * 转账金额
     */
    private BigDecimal amount;

    /**
     * 转账状态
     */
    private String transferStatus;


    /**
     * 转账交易总id
     */
    private Integer transTotalId;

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
