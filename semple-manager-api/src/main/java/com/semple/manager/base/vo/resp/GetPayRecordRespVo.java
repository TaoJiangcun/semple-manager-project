package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetPayRecordRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/6 17:07
 * @Version 1.0
 */
@Data
public class GetPayRecordRespVo implements Serializable {


    private String id;

    //打款账户名称
    private String payAcctName;

    //打款账户账号
    private String payAcctNo;

    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;

    //收款账户账号
    private BigDecimal payAmount;

    //到账时间
    private String receivedTime;

    //到账时间
    private String claimStatus;
}
