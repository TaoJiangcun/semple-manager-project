package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

/**
 * @author longfei
 * @classname ExportImportAdvertiserAcctFailRecordVo
 * @date 2024-09-27 09:33
 * @description 导出导入广告账户失败记录
 */
@Data
public class ExportImportTxAdvertiserAcctFailRecordVo {
    //账户名称
    @ExcelColumn(title = "账户名称" , value = 0)
    private String advertiserName;
    //广告账户id
    @ExcelColumn(title = "账户id", value = 1)
    private String advertiserId;
    //客户名称
    @ExcelColumn(title = "所属客户", value = 2)
    private String custName;

    @ExcelColumn(title = "所属代理商", value = 3)
    private String agentName;

    @ExcelColumn(title = "行业分类", value = 4)
    private String industryClassName;
    // 投放形式
    @ExcelColumn(title = "投放形式", value = 5)
    private String distributionMode;
    //一级行业
    @ExcelColumn(title = "一级行业", value = 6)
    private String firstIndustry;
    //二级行业
    @ExcelColumn(title = "二级行业", value = 7)
    private String secondIndustry;
    @ExcelColumn(title = "失败原因", value = 10)
    private String desc;
}
