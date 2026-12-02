package com.semple.manager.base.vo.resp.xhs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.handle.BigDecimalToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zengzhewen
 * @date 2026/1/7 10:33
 * @description:
 */
@Data
public class XhsBalanceDayAccountRespVo {

    /**
     * ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 子账户ID
     */
    private String subAdvertiserId;

    /**
     * 子账户名称
     */
    private String subAdvertiserName;

    /**
     * 投放账户ID
     */
    private String campaignAccountId;

    /**
     * 日期
     */
    private String dateStr;

    /**
     * 账户余额
     */
    @JsonSerialize(using = BigDecimalToStringSerializer.class)
    private BigDecimal balance;

    /**
     * 客户ID
     */
    private String custId;
    private String custName;

    /**
     * 负责人
     */
    private String responsName;

    /**
     * 负责人部门
     */
    private String responsDept;
}
