package com.semple.manager.base.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 红黄牌扣罚列表的查询结果。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class QueryRedYellowPenaltyRespVo {

    /**
     * 红黄牌扣罚记录 ID。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 关联的账户扣罚记录 ID。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long accountPenaltyId;

    /**
     * 所属客户 ID。
     */
    private String custId;

    /**
     * 所属客户名称。
     */
    private String custName;

    /**
     * 客户负责人名称。
     */
    private String responsName;

    /**
     * 客户负责人所属部门名称。
     */
    private String deptName;

    /**
     * 巨量广告账户 ID。
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long advertiserId;

    /**
     * 广告账户名称。
     */
    private String advertiserName;

    /**
     * 红黄牌类型：1-红牌，2-黄牌，3-0.75张黄牌。
     */
    private Integer cardType;

    /**
     * 扣罚金额。
     */
    private BigDecimal penaltyAmount;

    /**
     * 承担罚金的客户资金账户名称。
     */
    private String customerReserveAcctName;

    /**
     * 扣罚备注。
     */
    private String remark;

    /**
     * 审批状态：1-审批中，2-已拒绝，3-已同意。
     */
    private Integer approvalStatus;

    /**
     * 添加人名称。
     */
    private String createName;

    /**
     * 记录添加时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
