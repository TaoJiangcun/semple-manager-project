package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayeeTransferAmoutDetailRespVo {


    //授信竞价
    private BigDecimal creditBidding;

    //授信品牌
    private BigDecimal creditBrand;


    //授信通用
    private BigDecimal creditGeneral;


    //预付竞价
    private BigDecimal prepayBidding;


    // 预付品牌
    private BigDecimal prepayBrand;


    //预付通用
    private BigDecimal prepayGeneral;


    //总限制额度
    private BigDecimal totalAmountLimit;


    //非品牌最小转账余额
    private BigDecimal nonBrandMinTransferBalance;


    //加款方id
    private Long payeeId;


    public PayeeTransferAmoutDetailRespVo(){
        creditBidding=BigDecimal.ZERO;
        creditBrand = BigDecimal.ZERO;
        creditGeneral=BigDecimal.ZERO;
        prepayBidding=BigDecimal.ZERO;
        prepayBrand=BigDecimal.ZERO;
        prepayGeneral=BigDecimal.ZERO;
    }
}
