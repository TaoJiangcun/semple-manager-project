package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author longfei
 * @classname QueryAdvancesDelayApprovalRespVo
 * @date 2024-10-17 14:30
 * @description 垫款延时审批查询返回对象
 */
@Data
public class QueryAdvancesDelayApprovalRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private Long advancesId;

    private String applicantId;
    private String applicantName;

    private String custId;
    private String custName;

    private BigDecimal advancesAmount;

    private BigDecimal usedAmount;

    private BigDecimal addAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date dueReturnTime;
    private String returnTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date delayReturnTime;

    private Integer advancesType;
    // 回款时间类型
    private Integer returnTimeType;

    private String des;


    private String approvalCode;

    private String approvalStatusCode;
    private String approvalStatusDesc;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
