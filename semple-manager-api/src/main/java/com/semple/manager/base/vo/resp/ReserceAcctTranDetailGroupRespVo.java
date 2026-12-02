package com.semple.manager.base.vo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengzhewen
 * @date 2025/3/27 14:18
 * @description: 资金明细分组统计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserceAcctTranDetailGroupRespVo {

    /**
     * 交易类型{link ReserveTranType}
     */
    private String tranType;

    /**
     * 金额
     */
    private String amount;
}
