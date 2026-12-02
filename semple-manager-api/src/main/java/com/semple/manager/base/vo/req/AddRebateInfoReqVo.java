package com.semple.manager.base.vo.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * packageName com.semple.manager.base.vo.req
 *
 * @author feilong
 * @version JDK 8
 * @className AddRebateInfoReqVo
 * @date 2024/7/3
 * @description TODO
 */

@Data
public class AddRebateInfoReqVo implements Serializable {

    // 客户id
    private String custId;

    // 代理商code
    private Long agentId;

    // 账户分类code
    private Long acctTypeId;

    private Long acctTypeRuleId;

    // 行业分类code
    private Long industryTypeId;

    // 系统标签code
    private Long systemTagId;

    // 对公政策
    private BigDecimal publicPolicy;

    // 对公后返
    private BigDecimal publicAfter;

    // 对私政策
    private BigDecimal privatePolicy;

    // 对私后返
    private BigDecimal privateAfter;

    // 返点类型id
    private Long rebateTypeId;


    // 生效状态
    private String effectiveStatusCode;

    // 生效时间
    private Date effectiveTime;

    private String createdBy;

}
