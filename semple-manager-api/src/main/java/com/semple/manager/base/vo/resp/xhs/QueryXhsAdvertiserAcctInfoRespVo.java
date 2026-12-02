package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author feilong
 * @date 2025年03月19日 10:05
 * @description 小红书账户信息返回
 */
@Data
public class QueryXhsAdvertiserAcctInfoRespVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 子账户名称
    private String subAdvertiserName;

    // 子账户id
    private String subAdvertiserId;

    // 投放账号id
    private String campaignAccountId;

    // 品牌广告主
    private String brandAdvertiser;

    // 开户主体
    private String openSubject;

    // 账户行业
    private String accountIndustry;

    private String email;
    private Integer status;

    // 代理商
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    private String agentName;

    // 开户时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date openTime;

    // 所属客户
    private String custId;

    private String custName;

    // 运营类型
    private Integer operationType;

    private String operationTypeDesc;

    private String responsName;
    private String responsDept;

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

    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdTime;
}
