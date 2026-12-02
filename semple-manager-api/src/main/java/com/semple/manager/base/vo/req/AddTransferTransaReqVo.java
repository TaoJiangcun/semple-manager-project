package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName AddTransferTransaReqVo
 * @Description 添加转账交易明细记录请求vo
 * @Author aofaming
 * @Date 2024/5/11 15:43
 * @Version 1.0
 */
@Data
public class AddTransferTransaReqVo implements Serializable {

    /**
     * 转出Id
     */
    private Long tranOutAccountId;

    /**
     * 转入id
     */
    private Long tranInAccountId;

    /**
     * 转账金额
     */
    private BigDecimal amount;



    private BigDecimal creditGeneral;


    private BigDecimal prepayGeneral;
}
