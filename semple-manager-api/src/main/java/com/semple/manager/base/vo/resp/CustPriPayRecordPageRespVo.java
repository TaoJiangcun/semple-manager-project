package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhewen
 * @date 2025/3/31 14:23
 * @description: 对私打款记录
 */
@Data
public class CustPriPayRecordPageRespVo {

    /**
     * ID
     */
    private String id;

    /**
     * 打款日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date receivedTime;

    /**
     * 打款账号
     */
    private String payAcctName;

    /**
     * 打款账号
     */
    private String payAcctNo;

    /**
     * 打款金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal payAmount;

    /**
     * 收款账户名称
     */
    private String collectAcctName;

    /**
     * 收款账户账号
     */
    private String collectAcctNo;

    private String screenshot;

    /**
     * 打款截图
     */
    private List<String> screenshotList;

    /**
     * 认领人
     */
    private String claimBy;
    @JsonIgnore
    private String claimById;

    /**
     * 认领时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm",timezone = "GMT+8")
    private Date claimTime;

    /**
     * 客户名称
     */
    private String custName;

    /**
     * 审核状态 (1:待审核 2:已审核)
     */
    private Integer approvalStatus;

    /**
     * 补充金额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal extraAmount;

    /**
     * 驳回原因
     */
    private String rejectReason;

}
