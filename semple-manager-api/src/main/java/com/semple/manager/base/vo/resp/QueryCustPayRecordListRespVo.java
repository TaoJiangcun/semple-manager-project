package com.semple.manager.base.vo.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName QueryCustPayRecordListRespVo
 * @Description 查询对公打款列表返回vo
 * @Author aofaming
 * @Date 2024/8/2 16:03
 * @Version 1.0
 */
@Data
public class QueryCustPayRecordListRespVo  implements Serializable {



    private String id;

    //所属客户名称
    private String custId;
    private String custName;

    //负责人
    private String responsName;

    //部门
    private String deptName;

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
    private String receivedTime;

    //审批状态
    private String approvalStatus;

    //认领状态
    private String claimStatus;

    //认领时间
    private String claimTime;

    //打款截图
    private String payScreenshot;

    //记录类型
    private String recordType;
}
