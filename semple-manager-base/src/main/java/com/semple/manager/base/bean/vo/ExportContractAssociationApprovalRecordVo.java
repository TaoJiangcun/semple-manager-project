package com.semple.manager.base.bean.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2026年02月09日 10:42
 * @description
 */
@Data
public class ExportContractAssociationApprovalRecordVo {
    @ExcelColumn(value = 0, title = "审批状态")
    private String approvalStatusDesc;

    @ExcelColumn(value = 1, title = "合同状态")
    private String contractStatusDesc;

    @ExcelColumn(value = 2, title = "合同类型")
    private String contractTypeDesc;

    // 广告主主体名称
    @ExcelColumn(value = 3, title = "广告主主体名称")
    private String advertiserEntityName;

    // 关联主体名称
    @ExcelColumn(value = 4, title = "关联/报备主体")
    private String associatedEntity;

    // 公司主体
    @ExcelColumn(value = 5, title = "我司主体")
    private String companyPrincipal;

    // 相关截图
    @ExcelColumn(value = 6, title = "相关截图")
    private String relatedScreenshot;

    // 关联合同归档文件
    @ExcelColumn(value = 7, title = "关联合同附件")
    private String archivedFiles;
    @ExcelColumn(value = 8, title = "备注")
    private String remark;

    // 申请人
    @ExcelColumn(value = 9, title = "申请人")
    private String applicantName;

    @ExcelColumn(value = 10, title = "申请时间")
    private String createTimeStr;
    private Date createTime;
}
