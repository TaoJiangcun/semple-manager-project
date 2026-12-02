package com.semple.manager.base.vo.resp;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/10/30 14:58
 * @description: 巨量二代失败订单
 */
@Data
public class ExportOceanSecondaryFailRecordVo {

    @ExcelColumn(title = "交易类型", value = 0)
    private String payType;

    @ExcelColumn(title = "所属代理商", value = 1)
    private String agentName;

    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    @ExcelColumn(title = "账户ID", value = 3)
    private String advertiserId;

    @ExcelColumn(title = "交易时间", value = 4)
    private String tranTime;

    @ExcelColumn(title = "交易金额", value = 5)
    private String amount;

    @ExcelColumn(title = "资金账户ID", value = 6)
    private String customerReserveId;

    @ExcelColumn(title = "是否增减资金账户余额（是/否）", value = 7)
    private String changeFundAccount;

    @ExcelColumn(title = "订单备注", value = 8)
    private String remark;

    @ExcelColumn(title = "失败原因", value = 9)
    private String failReason;
}
