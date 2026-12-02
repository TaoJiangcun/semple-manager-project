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
public class ExportImportAdvertiserAcctFailRecordVo {
    //客户名称
    @ExcelColumn(title = "所属客户", value = 0)
    private String custName;
    @ExcelColumn(title = "所属代理商", value = 1)
    private String agentName;
    //账户类型
    @ExcelColumn(title = "账户分类", value = 2)
    private String acctTypeName;
    //广告账户id
    @ExcelColumn(title = "账户id", value = 3)
    private String advertiserId;
    //账户名称
    @ExcelColumn(title = "账户名称" , value = 4)
    private String advertiserName;
    //账户主体
    @ExcelColumn(title = "账户主体", value = 5)
    private String advertiserSubject;
    //系统标签
    @ExcelColumn(title = "系统标签", value = 6)
    private String systemTagName;
    // 投放形式
    @ExcelColumn(title = "投放形式", value = 7)
    private String distributionModeName;
    //一级行业
    @ExcelColumn(title = "一级行业", value = 8)
    private String firstIndustryName;
    //二级行业
    @ExcelColumn(title = "二级行业", value = 9)
    private String secondIndustryName;
    @ExcelColumn(title = "失败原因", value = 10)
    private String desc;
}
