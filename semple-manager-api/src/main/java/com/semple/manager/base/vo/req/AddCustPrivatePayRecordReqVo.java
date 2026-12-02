package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName AddCustPrivatePayRecordReqVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/10/25 9:55
 * @Version 1.0
 */
@Data
public class AddCustPrivatePayRecordReqVo implements Serializable {

    private String id;


    @NotBlank(message = "所属客户必填!")
    private String custId;

    @NotNull(message = "打款人必填!")
    private Long payAcctId;

    @NotNull(message = "打款金额必填!")
    private BigDecimal amount;

    //补充金额
    private BigDecimal extraAmount;

    //补充原因
    private String reason;

    @NotNull(message = "收款账户必填!")
    private Long receiptId;

    //打款截图
    private List<String> payScreenshot;

    //到账时间
    @NotBlank(message = "打款日期必填!")
    private String receivedTime;

    /**
     * 打款人名称
     */
    private String payUserName;

    /**
     * 类型（1:单条录入 2:批量导入）
     */
    private Integer type;
}
