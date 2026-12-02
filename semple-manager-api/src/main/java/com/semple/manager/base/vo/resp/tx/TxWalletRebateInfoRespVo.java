package com.semple.manager.base.vo.resp.tx;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author feilong
 * @date 2025年11月06日 16:25
 * @description
 */
@Data
public class TxWalletRebateInfoRespVo {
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

    @JsonSerialize(using = ToStringSerializer.class)
    private Long walletId;

    private String walletName;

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
    private Long rebateTypeId;

    // 生效状态
    private String effectiveStatusCode;
    private String effectiveStatusDesc;

    // 生效时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date effectiveTime;

    // 结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone="GMT+8")
    private Date endTime;
    // 创建人
    private String createBy;

    /**
     * 系统标签
     */
    private String tag;

    /**
     * 账户分类
     */
    private String acctTypeName;
}
