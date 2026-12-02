package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增红黄牌扣罚记录的请求参数。
 *
 * @author  huyao
 * @date    2026/10/27
 */
@Data
public class AddRedYellowPenaltyReqVo {

    /**
     * 关联的账户扣罚记录 ID。
     */
    @NotNull(message = "关联扣罚记录不可为空")
    private Long accountPenaltyId;

    /**
     * 红黄牌类型：1-红牌，2-黄牌，3-0.75张黄牌。
     */
    @NotNull(message = "红黄牌类型不可为空")
    private Integer cardType;

    /**
     * 扣罚金额，最小值为 0.01。
     */
    @NotNull(message = "扣罚金额不可为空")
    @DecimalMin(value = "0.01", message = "扣罚金额必须大于0")
    private BigDecimal penaltyAmount;

    /**
     * 用于冻结及扣除罚金的客户资金账户 ID。
     */
    @NotBlank(message = "资金账户不可为空")
    private String custReserveAcctId;

    /**
     * 扣罚备注，最多 100 字。
     */
    @Size(max = 100, message = "备注最多可输入100字")
    private String remark;
}
