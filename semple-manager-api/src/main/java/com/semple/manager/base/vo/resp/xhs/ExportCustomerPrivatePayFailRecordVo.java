package com.semple.manager.base.vo.resp.xhs;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/18 17:58
 * @description: 导入小红书对私打款记录失败数据excel映射类
 */
@Data
public class ExportCustomerPrivatePayFailRecordVo {

    /**
     * 客户名称
     */
    @ExcelColumn(title = "所属客户", value = 0)
    private String custName;

    /**
     * 打款人
     */
    @ExcelColumn(title = "打款人", value = 1)
    private String payUserName;

    /**
     * 打款金额
     */
    @ExcelColumn(title = "打款金额", value = 2)
    private String payAmount;

    /**
     * 收款账户
     */
    @ExcelColumn(title = "收款账户", value = 3)
    private String collectAcctNo;

    /**
     * 收款账号
     */
    @ExcelColumn(title = "收款账号", value = 4)
    private String collectAcctName;

    /**
     * 打款日期 格式：yyyy-MM-dd
     */
    @ExcelColumn(title = "打款日期", value = 5)
    private String payTime;

    /**
     * 打款截图
     */
    @ExcelColumn(title = "打款凭证", value = 6)
    private String payScreenshot;

    /**
     * 失败原因
     */
    @ExcelColumn(title = "失败原因", value = 7)
    private String failReason;
}
