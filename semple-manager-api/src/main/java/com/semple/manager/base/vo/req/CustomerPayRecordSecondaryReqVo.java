package com.semple.manager.base.vo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/24 11:29
 * @description: 二代对公打款认领入参
 */
@Data
public class CustomerPayRecordSecondaryReqVo {


    /***
     * 业务类型 (1 打款 / 2 退款)
     */
    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    /**
     * 业务属性 打款→ 1.客户打款端口 / 2.我司打款端口，退款→ 1.端口退款客户 / 2.端口退款我司
     */
    @Min(value = 1,message = "打款属性选择有误")
    @Max(value = 2,message = "打款属性选择有误")
    @NotNull(message = "业务属性不能为空")
    private Integer payAttribute;

    /**
     * 代理商ID
     */
    private Long agentId;

    /**
     * 客户ID
     */
    private String custId;

    /**
     * 二代收款账户ID
     */
    private Long recipientId;

    /**
     * 打款账户
     */
    @NotBlank(message = "打款账户不能为空")
    private String payAcctName;

    /**
     * 打款账号，选填。
     */
    private String payAcctNo;

    /**
     * 金额
     */
    @NotNull(message = "交易金额不能为空")
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal payAmount;

    /**
     * 打款时间
     */
    @NotNull(message = "交易时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date receivedTime;


    @NotEmpty(message="收款账户不能为空")
    private String  receiptName;


    @NotNull(message="收款账号不能为空")
    private String  bankNo;


    private String bankName;
    /**
     * 打款凭证
     */
    private AddApprovalFilesReqVo file;

    /**
     * 当前登录企业 ID，由请求头填充。
     */
    @JsonIgnore
    private Long corporateId;
    /**
     * 申请人用户 ID，由请求头填充。
     */
    @JsonIgnore
    private String createBy;
}
