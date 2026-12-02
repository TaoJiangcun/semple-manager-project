package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName AddTransferCapitalReqVo
 * @Description 添加交易类型请求vo
 * @Author aofaming
 * @Date 2024/5/11 12:01
 * @Version 1.0
 */
@Data
public class AddTransferCapitalReqVo implements Serializable {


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

}
