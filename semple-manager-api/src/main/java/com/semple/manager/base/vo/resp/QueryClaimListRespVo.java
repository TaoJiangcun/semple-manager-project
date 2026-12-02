package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryClaimListRespVo
 * @Description 查询已认领对公打款列表返回vo
 * @Author aofaming
 * @Date 2024/8/6 15:17
 * @Version 1.0
 */
@Data
public class QueryClaimListRespVo implements Serializable {

    private String id;

    private String custId;

    //所属客户名称
    private String custName;

    //负责人
    private String responsName;

    //打款账户名称
    private String payAcctName;

    //打款账户账号
    private String payAcctNo;

    //收款账户名称
    private String collectAcctName;

    //收款账户账号
    private String collectAcctNo;

    //打款金额
    private BigDecimal payAmount;

    //到账时间
    private String  receivedTime;

   //对公打款账户名称
    private String reserveFundName;


    private String reserveFundId;

    //打款类型
    private String bussinessType;

    //打款认领人
    private String claimBy;

    //认领时间
    private String claimTime;

    //打款截图
    private String payScreenshot;

    /**
     * 负责人
     */
    private String responsId;
}
