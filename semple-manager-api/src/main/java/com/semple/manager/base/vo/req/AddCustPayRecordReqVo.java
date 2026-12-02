package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName AddCustPayRecordReqVo
 * @Description 添加对公打款记录
 * @Author aofaming
 * @Date 2024/8/2 16:49
 * @Version 1.0
 */
@Data
public class AddCustPayRecordReqVo implements Serializable {


    //所属客户
    public String custId;


    //打款账户id
    @NotNull(message = "打款账户必填!")
    private Long payAcctId;

    //收账账户id
    @NotNull(message = "收账账户必填!")
    private Long receiptId;


    //打款金额
    @NotNull(message = "打款金额必填!")
    private BigDecimal payAmount;

    //打款截图
    private String payScreenshot;


    //到账时间
    @NotEmpty(message = "到账时间必填!")
    private String receivedTime;

    //流水号
    private String serialNum;

    //账户余额
    private BigDecimal balance;
}
