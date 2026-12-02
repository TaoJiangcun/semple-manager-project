package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @ClassName PayRecordApproveVo
 * @Description 上传打款审核文件vo
 * @Author aofaming
 * @Date 2024/8/5 17:56
 * @Version 1.0
 */
@Data
public class UploadPayRecordApproveVo {


    //打款账户名称
    @ExcelColumn(value = 0, title = "打款账户")
    private String payAcctName;

    //打款账户账号
    @ExcelColumn(value = 1, title = "打款账号")
    private String payAcctNo;


    //收款账户名称
    @ExcelColumn(value = 2, title = "收款账户")
    private String collectAcctName;

    //收款账户账号
    @ExcelColumn(value = 3, title = "收款账号")
    private String collectAcctNo;

    //打款金额
    @ExcelColumn(value = 4, title = "打款金额")
    private BigDecimal payAmount;


    //打款时间
    @ExcelColumn(value = 5, title = "打款时间")
    private String receivedTime;

    //备注
    @ExcelColumn(value = 6, title = "备注")
    private String remark;
}
