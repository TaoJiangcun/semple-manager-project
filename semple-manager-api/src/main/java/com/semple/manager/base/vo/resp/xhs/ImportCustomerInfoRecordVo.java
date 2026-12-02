package com.semple.manager.base.vo.resp.xhs;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author zengzhewen
 * @date 2025/3/12 10:04
 * @description: 导入小红书广告账户excel映射类
 */
@Data
public class ImportCustomerInfoRecordVo {
    /**
     * 客户名称
     */
    @ExcelColumn(title = "客户名称", value = 0)
    private String custName;


    /**
     * 客户类型（直客or渠道）
     */
    @ExcelColumn(title = "客户类型（直客or渠道）", value = 1)
    private String acctTypeName;

    @ExcelColumn(title = "标签", value = 2)
    private String tags;

    @ExcelColumn(title = "客户标识", value = 3)
    private String custMarker;

    /**
     * 客户负责人（手机号）
     */
    @ExcelColumn(title = "客户负责人（手机号）", value = 4)
    private String responsName;

    /**
     * 客户媒介（手机号）
     */
    @ExcelColumn(title = "客户媒介（手机号）", value = 5)
    private String mediumName;

    /**
     * 客户联系人
     */
    @ExcelColumn(title = "客户联系人", value = 6)
    private String liaisonName;

    /**
     * 联系电话
     */
    @ExcelColumn(title = "联系电话", value = 7)
    private String phone;

    /**
     * 打款类型（垫款客户or即打即充or备款客户）
     */
    @ExcelColumn(title = "打款类型（垫款客户or即打即充or备款客户）", value = 8)
    private String paymentType;

    /**
     * 客户商务（手机号）
     */
    @ExcelColumn(title = "客户商务（手机号）", value = 9)
    private String businessName;

    /**
     * 资金账户名称
     */
    @ExcelColumn(title = "资金账户名称", value = 10)
    private String reserveAcctName;

    /**
     * 资金账户类型（对公or对私）
     */
    @ExcelColumn(title = "资金账户类型（对公or对私）", value = 11)
    private String reserveAcctbusinessType;

    /** recipient_info.bank_card_num，多个账号用逗号或分号分隔，单元格请使用文本格式。 */
    @ExcelColumn(title = "收款账号", value = 12)
    private String recipientBankCardNums;
}
