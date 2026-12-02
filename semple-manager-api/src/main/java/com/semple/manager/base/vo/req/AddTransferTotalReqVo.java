package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName AddTransferTotalReqVo
 * @Description 添加交易总表请求vo
 * @Author aofaming
 * @Date 2024/5/11 15:34
 * @Version 1.0
 */
@Data
public class AddTransferTotalReqVo implements Serializable {


    /**
     * 转账总金额
     */
    private BigDecimal amount;

    /**
     * 转账状态
     */
    private Long agentId;


    /**
     * 请求幂等id
     */
    private String bizRequestNo;


    /***
     * 锚定方id
     * @author aofaming
     * @date 2024/5/20 15:57
       * @param null 
       
     */
    private Long accountId;


    /**
     *  媒介用户id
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



    List<AddTransferTransaReqVo> capitalList;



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
    private String transferFinishtime;
}
