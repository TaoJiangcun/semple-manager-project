package com.semple.manager.common.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName CollectTransferDetailBean
 * @Description TODO
 * @Author aofaming
 * @Date 2024/5/14 11:47
 * @Version 1.0
 */
@Data
public class CollectTransferDetailBean {


    private Long collectAccountId;


    //授信竞价
    private BigDecimal creditBidding;


    //预付竞价
    private BigDecimal prepayBidding;


    //预付通用
    private BigDecimal prepayGeneral;


    //授信通用
    private BigDecimal creditGeneral;


    private BigDecimal collectTotalAmountLimit;


    public  CollectTransferDetailBean(){
        creditBidding=BigDecimal.ZERO;
        prepayBidding=BigDecimal.ZERO;
        prepayGeneral=BigDecimal.ZERO;
        creditGeneral=BigDecimal.ZERO;
        collectTotalAmountLimit=BigDecimal.ZERO;
    }
}
