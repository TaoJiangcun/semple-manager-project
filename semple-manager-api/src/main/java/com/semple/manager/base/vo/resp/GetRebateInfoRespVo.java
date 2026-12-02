package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName GetRebateInfoRespVo
 * @Description TODO
 * @Author aofaming
 * @Date 2024/8/23 14:49
 * @Version 1.0
 */
@Data
public class GetRebateInfoRespVo implements Serializable {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 客户id
    private String custId;

    // 代理商code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 账户分类code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    // 行业分类code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryTypeId;


    // 行业分类名称
    private String industryTypeName;

    // 系统标签code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long rebateTypeId;

    // 返点类型名称
    private String rebateTypeName;


    // 生效状态
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}
