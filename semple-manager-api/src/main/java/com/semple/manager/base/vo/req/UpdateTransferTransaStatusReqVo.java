package com.semple.manager.base.vo.req;


import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName UpdateTransferTransaStatusReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/11 18:20
 * @Version 1.0
 */
@Data
public class UpdateTransferTransaStatusReqVo implements Serializable {


    /**
     * 转账交易总表记录
     */
    private Integer transTotalId;


    /**
     * 转出Id
     */
    private Long tranOutAccountId;

    /**
     * 转入id
     */
    private Long tranInAccountId;


    /**
     * 转账交易总表状态
     */
    private String transferStatus;


    /**
     * 转账交易金额
     */
    private BigDecimal transferAmount;
    
    
    /****
     * 
     * @author aofaming
     * @date 2024/5/17 12:17
       * @param null 
       
     */
    private List<UpdateTransferCapitaStatusReqVo> updateCapitalStatusList;

}
