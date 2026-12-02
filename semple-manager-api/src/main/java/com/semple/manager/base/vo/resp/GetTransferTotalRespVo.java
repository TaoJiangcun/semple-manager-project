package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName GetTransferTotalRespVo
 * @Description 获取转账总记录返回vo
 * @Author aofaming
 * @Date 2024/5/17 11:35
 * @Version 1.0
 */
@Data
public class GetTransferTotalRespVo implements Serializable {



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
     * 代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;


    /**
     * 用户id
     */
    private String userId;


    /**
     * 账户类型 qianchuan, ad
     */
    private String accountType;


    /**
     * 账户类型 semple,youjiaze
     */
    private String agent;


    /**
     * 交易redis key
     */
    private String transferRedisKey;

    /**
     * 转账状态
     */
    private String transferStatus;


    /**
     * 转账单号
     */
    private String transferSerial;
    
    

    /***
     * 转账交易明细
     * @author aofaming
     * @date 2024/5/17 11:37
       * @param null 
       
     */
    private List<GetTransferTransaRespVo> transaList;
}
