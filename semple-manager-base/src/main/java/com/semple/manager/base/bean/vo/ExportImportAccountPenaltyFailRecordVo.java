package com.semple.manager.base.bean.vo;

/**
 * @author feilong
 * @date 2025年08月04日 13:53
 * @description 账户扣罚导入失败记录
 */

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExportImportAccountPenaltyFailRecordVo {
    @ExcelColumn(title = "所属客户ID", value = 0)
    private String custId;

    // 巨量广告账户id
    @ExcelColumn(title = "账户ID", value = 1)
    private String advertiserId;

    // 消耗金额
    @ExcelColumn(title = "消耗金额", value = 2)
    private BigDecimal consumptionAmount;

    //扣罚倍数
    @ExcelColumn(title = "扣罚倍数", value = 3)
    private BigDecimal penaltyMulti;

    // 返点政策
    @ExcelColumn(title = "返点政策", value = 4)
    private BigDecimal rebatePolicy;


    // 资金账户id
    @ExcelColumn(title = "资金账户id", value = 5)
    private String custReserveAcctId;

    //备注
    @ExcelColumn(title = "备注", value = 6)
    private String remark;
    @ExcelColumn(title = "失败原因", value = 10)
    private String desc;
}
