package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zengzhewen
 * @date 2025/7/24 14:27
 * @description: 二代对公打款分页返回
 */
@Data
public class CustomerPayRecordSecondaryRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;


    /***
     *  业务类型 (1 打款 / 2 退款)
     */
    private Integer businessType;

    /**
     * 业务属性 打款→ 1.客户打款端口 / 2.我司打款端口，退款→ 1.端口退款客户 / 2.端口退款我司
     */
    private Integer payAttribute;

    /**
     * 审批编号
     */
    private String approvalCode;

    /**
     * 审批状态 {link ApprovalStatusEnum#getCode()}
     */
    private String approvalStatusCode;

    /**
     * 客户ID
     */
    private String custName;
    @JsonIgnore
    private String custId;

    /**
     * 负责人
     */
    private String responseName;
    @JsonIgnore
    private String responseId;

    /**
     * 负责人部门
     */
    private String deptName;
    @JsonIgnore
    private String deptId;

    /**
     * 资金账户ID
     */
    private String reserveFundName;
    @JsonIgnore
    private String reserveFundId;

    /**
     * 二代打款账户名称
     */
    private String payAcctName;

    /**
     * 二打款账号
     */
    private String payAcctNo;

    /**
     * 交易金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal payAmount;

    /**
     * 交易时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date receivedTime;

    /**
     * 收款账户
     */
    private String receiptName;

    /**
     * 收款账号
     */
    private String bankNo;

    /**
     * 代理商ID
     */
    private String agentName;
    @JsonIgnore
    private Long agentId;

    /**
     * 打款截图
     */
    private String payScreenshot;

    /**
     * 认领人
     */
    private String createName;
    @JsonIgnore
    private String createBy;

    /**
     * 认领时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date createTime;

    /**
     * 显示名称（客户打款时显示客户名称，代理商打款时显示代理商名称）
     */
    private String showName;

    /**
     * 打款属性-代理商id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payAgentId;
    private String payAgentName;
}
