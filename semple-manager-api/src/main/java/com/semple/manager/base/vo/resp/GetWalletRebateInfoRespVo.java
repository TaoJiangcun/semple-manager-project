package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName GetRebateInfoRespVo
 * @Description 获取钱包返点信息
 * @Author aofaming
 * @Date 2024/8/23 14:49
 * @Version 1.0
 */
@Data
public class GetWalletRebateInfoRespVo implements Serializable {

    private Long id;

    // 客户id
    private String custId;

    // 代理商code
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentId;

    // 账户分类code
    private Long acctTypeId;

    //钱包id
    private Long walletId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型名称
    private String rebateTypeName;


    // 生效状态
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    // 结束时间
    private Date endTime;
}
