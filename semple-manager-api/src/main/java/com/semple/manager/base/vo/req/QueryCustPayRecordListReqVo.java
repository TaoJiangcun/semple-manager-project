package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryCustPayRecordListReqVo
 * @Description 查询客户对公打款记录列表
 * @Author aofaming
 * @Date 2024/8/2 15:59
 * @Version 1.0
 */
@Data
public class QueryCustPayRecordListReqVo implements Serializable {


    // 第几页
    @NotNull(message = "第几页不能为空")
    private Integer pageIndex;

    // 每页条数
    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;


    @NotEmpty(message = "审核状态不能为空")
    private String approvalStatus;

    private String id;

    private Long payAcctId;

    private Long payAcctNoId;

    private Long receiptId;

    private Long receiptNoId;

    private BigDecimal payAmount;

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

    private String custId;
}
