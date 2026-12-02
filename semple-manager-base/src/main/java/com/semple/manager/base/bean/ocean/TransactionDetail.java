package com.semple.manager.base.bean.ocean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName: TransactionDetail
 * @Description:
 * @Author: qinjing
 * @Date:2024/5/20 21:57
 * @Version: 1.0
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDetail {
    /***
     * 返点后金额
     */
    Double AmountAfterRebate;
    /***
     * 返点前金额
     */
    Double AmountBeforeRebate;
    /***
     * 后端明细记录ID
     */
    String Id;
    /***
     * 返点
     */
    Double Rebate;
    /***
     * 返点类型
     */
    String RebateType;
    /***
     * 备款账户记录ID
     */
    Long ReserveAccountId;
    /***
     * 平台交易记录Id
     */
    String TransactionID;

}
