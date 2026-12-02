package com.semple.manager.base.bean.xhs.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author feilong
 * @date 2025年03月19日 16:08
 * @description
 */
@Data
public class ExportImportXhsAdvertiserAcctFailRecordVo {
    @ExcelColumn(title = "子账户名称", value = 0)
    private String subAdvertiserName;

    // 子账户id
    @ExcelColumn(title = "子账户ID", value = 1)
    private String subAdvertiserId;

    // 投放账号id
    @ExcelColumn(title = "投放账号ID", value = 2)
    private String campaignAccountId;

    // 品牌广告主
    @ExcelColumn(title = "品牌广告主", value = 3)
    private String brandAdvertiser;

    // 开户主体
    @ExcelColumn(title = "开户主体", value = 4)
    private String openSubject;

    // 账户行业
    @ExcelColumn(title = "账户行业", value = 5)
    private String accountIndustry;

    // 邮箱
    @ExcelColumn(title = "邮箱", value = 5)
    private String email;

    // 开户时间
    @ExcelColumn(title = "开户时间", value = 6)
    private String openTime;

    // 所属客户
    @ExcelColumn(title = "所属客户", value = 7)
    private String custName;
    @ExcelColumn(title = "运营类型", value = 8)
    private String operationTypeDesc;
    @ExcelColumn(title = "所属代理商", value = 9)
    private String agentName;

    @ExcelColumn(title = "备注", value = 10)
    private String remarks;
}
