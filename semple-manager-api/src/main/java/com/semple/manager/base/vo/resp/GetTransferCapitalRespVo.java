package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetTransferCapitalRespVo
 * @Description 获取资金类型返回vo
 * @Author aofaming
 * @Date 2024/5/17 11:19
 * @Version 1.0
 */
@Data
public class GetTransferCapitalRespVo implements Serializable {



    /**
     * id
     */
    private Integer id;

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
}
