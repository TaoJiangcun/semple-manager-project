package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年07月30日 11:14
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountPenalty extends BaseEntity{
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String custId;

    // 巨量广告账户id
    private Long advertiserId;

    //账户名称
    private String advertiserName;

    // 消耗金额
    private BigDecimal consumptionAmount;

    //扣罚倍数
    private BigDecimal penaltyMulti;

    // 返点政策
    private BigDecimal rebatePolicy;

    //罚金
    private BigDecimal fine;

    // 资金账户id
    private String custReserveAcctId;

    // 凭证
    private String voucher;

    //备注
    private String remark;

    private Integer approvalStatus;
}
