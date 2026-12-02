package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 红黄牌扣罚记录，保存关联账户扣罚、罚金及审批状态。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RedYellowPenalty extends BaseEntity {

    /**
     * 红黄牌扣罚记录主键 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联的账户扣罚记录 ID。
     */
    private Long accountPenaltyId;

    /**
     * 所属客户 ID。
     */
    private String custId;

    /**
     * 巨量广告账户 ID。
     */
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
     * 承担罚金的客户资金账户 ID。
     */
    private String custReserveAcctId;

    /**
     * 扣罚备注。
     */
    private String remark;

    /**
     * 审批状态：1-审批中，2-已拒绝，3-已同意。
     */
    private Integer approvalStatus;
}
