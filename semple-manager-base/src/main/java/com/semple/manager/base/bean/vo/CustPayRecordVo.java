package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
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
public class CustPayRecordVo implements Serializable {



    //打款账户名称
    @ExcelColumn(value = 0,title = "打款账户")
    private String payAcctName;

    //打款账户账号
    @ExcelColumn(value = 1,title = "打款账号")
    private String payAcctNo;

    //收款账户名称
    @ExcelColumn(value = 2,title = "收款账户")
    private String collectAcctName;

    //收款账户账号
    @ExcelColumn(value = 3,title = "收款账号")
    private String collectAcctNo;


    //打款金额
    @ExcelColumn(value = 4,title = "打款金额")
    private BigDecimal payAmount;



    //到账时间
    @ExcelColumn(value = 5,title = "到账时间")
    private String receivedTime;


    //审批状态
    @ExcelColumn(value = 6,title = "审批状态")
    private String approvalStatus;


    //认领状态
    @ExcelColumn(value = 7,title = "认领状态")
    private String claimStatus;


    //认领时间
    @ExcelColumn(value = 8,title = "认领时间")
    private String claimTime;


    //打款截图
    @ExcelColumn(value = 9,title = "截图")
    private String payScreenshot;

    //所属客户名称
    @ExcelColumn(value = 10,title = "所属客户")
    private String custName;

    //负责人
    @ExcelColumn(value = 11,title = "负责人")
    private String responsName;

    //部门
    @ExcelColumn(value = 12,title = "类型")
    private String recordType;
}
