package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.resp
 *
 * @author feilong
 * @version JDK 8
 * @className RebateInfoRespVo
 * @date 2024/7/3
 * @description TODO
 */
@Data
public class RebateInfoRespVo implements Serializable {
    private String id;

    // 客户id
    private String custId;

    // 客户名称
    private String custName;

    // 代理商id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 代理商名称
    private String agentName;

    // 账户分类id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeId;

    // 账户分类名称
    private String acctTypeName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long acctTypeRuleId;

    private String acctTypeRuleName;

    // 行业分类id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long industryTypeId;

    // 行业分类名称
    private String industryTypeName;

    // 系统标签id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemTagId;

    // 系统标签名称
    private String systemTagName;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型名
    private String rebateTypeName;

    // 返点类型code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long rebateTypeId;

    // 生效状态
    private String effectiveStatusCode;
    private String effectiveStatusDesc;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private String effectiveTime;

    // 结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private String endTime;
    // 创建人
    private String createBy;
}
