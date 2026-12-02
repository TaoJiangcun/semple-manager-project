package com.semple.manager.out.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RpaTransferDetailReqVo implements Serializable {


    //授信竞价
    private String credit_bidding;

    //授信品牌
    private String credit_brand;

    //授信通用
    private String credit_general;

    //预付竞价
    private String prepay_bidding;

    // 预付品牌
    private String prepay_brand;

    //预付通用
    private String prepay_general;
}
