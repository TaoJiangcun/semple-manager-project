package com.semple.manager.common.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName: QueryTransferBalance
 * @Description:
 * @Author: qinjing
 * @Date:2024/5/8 16:45
 * @Version: 1.0
 */
@Data
public class QueryTransferBalance {
    BigDecimal deposit_amount;    //保证金金额
    BigDecimal total_transfer_amount; //最大可转金额
    BigDecimal account_balance; //广告账户余额


    List<CapitalDetailBean> capitalList; //资金类型明细list
}
