package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月25日 14:04
 * @description
 */
@Data
public class QueryXhsRebateInfoRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    //生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date effectiveTime;

    // 结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date endTime;

    //  生效状态
    private String effectiveStatusCode;

    // 小红书广告账户关联记录id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserAcctInfoId;

    // 小红书子账户id
    private String subAdvertiserId;

    // 子账户名称
    private String subAdvertiserName;

    // 所属客户
    private String custId;
    private String custName;

    // 代理商
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;
    private String agentName;

    // 返点类型
    private Integer rebateType;
    private String rebateTypeName;

    private BigDecimal publicPolicy;

    private BigDecimal publicAfter;

    private BigDecimal privatePolicy;

    private BigDecimal privateAfter;

    private String createBy;
    private String createName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    // 投放账号id
    private String campaignAccountId;
}
