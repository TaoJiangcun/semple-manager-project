package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author feilong
 * @date 2025年07月30日 14:56
 * @description
 */
@Data
public class AddAccountPenaltyReqVo {
    @NotBlank(message = "所属客户不可为空")
    private String custId;

    // 巨量广告账户id
    @NotNull(message = "账户Id不可为空")
    private Long advertiserId;

    // 消耗金额
    @NotNull(message = "消耗金额不可为空")
    private BigDecimal consumptionAmount;

    //扣罚倍数
    @NotNull(message = "扣罚倍数不可为空")
    private BigDecimal penaltyMulti;

    // 返点政策
    @NotNull(message = "返点政策不可为空")
    private BigDecimal rebatePolicy;

    // 资金账户id
    @NotBlank(message = "资金账户不可为空")
    private String custReserveAcctId;

    // 凭证
    private String voucher;

    //备注
    private String remark;
}
