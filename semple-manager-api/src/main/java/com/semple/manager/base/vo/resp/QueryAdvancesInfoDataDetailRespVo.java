package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author longfei
 * @classname QueryAdvancesInfoDataDetailRespVo
 * @date 2026-03-25 16:14:00
 * @description 获取垫款信息
 */
@Data
public class QueryAdvancesInfoDataDetailRespVo implements Serializable {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private Integer advancesStatus;

    // 垫款客户
    private String custId;
    private String custName;

    //客户负责人
    private String responsId;
    private String responsName;
    //  客户商务
    private String businessId;
    private String businessName;

    // 客户标签
    private String tagStr;

    // 垫款金额
    private BigDecimal amount;

    // 已使用垫款金额
    private BigDecimal usedAdvancesAmount;

    // 可使用垫款金额
    private BigDecimal unUsedAdvancesAmount;

    private Integer overdueNum;

    // 逾期小时数
    private Long overdueHours;

}
