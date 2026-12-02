package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName GetTransferTransaRespVo
 * @Description 获取转账交易明细返回vo
 * @Author aofaming
 * @Date 2024/5/17 11:30
 * @Version 1.0
 */
@Data
public class GetTransferTransaRespVo implements Serializable {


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
    
    
    /***
     * 转账资金类型集合
     * @author aofaming
     * @date 2024/5/17 11:38
       * @param null 
       
     */
    private List<GetTransferCapitalRespVo> capitalList;
}
