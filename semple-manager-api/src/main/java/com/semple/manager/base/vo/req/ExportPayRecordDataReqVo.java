package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName ExportPayRecordDataReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/11/1 10:53
 * @Version 1.0
 */
@Data
public class ExportPayRecordDataReqVo implements Serializable {


    private String approveStatus;

    private Long payAcctId;


    private Long receiptId;

    private Long receiptNoId;

    private BigDecimal amount;

    private String startTime;

    private String endTime;

    private String claimStatus;

    private String responsId;

    private Long  corporateId;

    private String payAcctName;

    private String payAcctNo;

    private String collectAcctName;

    private String collectAcctNo;
}
