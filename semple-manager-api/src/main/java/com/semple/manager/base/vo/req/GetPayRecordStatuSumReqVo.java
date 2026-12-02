package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName GetPayRecordStatuSumReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/31 16:16
 * @Version 1.0
 */
@Data
public class GetPayRecordStatuSumReqVo implements Serializable {

    private Long payAcctId;

    private Long payAcctNoId;

    private Long receiptId;

    private Long receiptNoId;

    private BigDecimal amount;

    //交易类型
    private String startTime;

    //交易类型
    private String endTime;

    private String claimStatus;


    private String responsId;

    private Long corporateId;

    private String payAcctName;

    private String payAcctNo;

    private String collectAcctName;

    private String collectAcctNo;

    private Integer approvalStatus;

    private String custId;
}
