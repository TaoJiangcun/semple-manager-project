package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetTransRecordRebateRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/9/2 15:14
 * @Version 1.0
 */
@Data
public class GetTransRecordRebateRespVo implements Serializable {


    private String tranType;

    private String advertiserId;

    private String advertiserName;

    private BigDecimal amount;

    private BigDecimal rebatePolicy;

    private BigDecimal rebateAmount;

    private String rebateTypeName;

    private String agentName;

    private String customerReserveName;

    private String acctTypeClassName;

    private String systemTagName;

    private String industryClassName;


}
