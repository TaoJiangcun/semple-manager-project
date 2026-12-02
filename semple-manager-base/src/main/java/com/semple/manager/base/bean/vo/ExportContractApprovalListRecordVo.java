package com.semple.manager.base.bean.vo;

import com.semple.manager.utils.annotation.ExcelColumn;
import lombok.Data;

import java.util.Date;

/**
 * @author feilong
 * @date 2026年01月27日 15:07
 * @description
 */
@Data
public class ExportContractApprovalListRecordVo {
    // 合同状态
    @ExcelColumn(value = 0, title = "合同状态")
    private String contractStatusDesc;
    // 复用记录id
    @ExcelColumn(value = 1, title = "复用合同Id")
    private Long reuseId;
    // 合同形式
    @ExcelColumn(value = 2, title = "合同形式")
    private String  contractForm;
    @ExcelColumn(value = 3, title = "合同业务")
    private String contractBusiness;
    @ExcelColumn(value = 4, title = "所属平台")
    private String platformName;
    @ExcelColumn(value = 5, title = "所属客户")
    private String custName;
    @ExcelColumn(value = 6, title = "客户负责人")
    private String responsName;
    @ExcelColumn(value = 7, title = "我司主体")
    private String companyPrincipal;
    @ExcelColumn(value = 8, title = "客户主体")
    private String custPrincipal;
    // 合同开始时间
    @ExcelColumn(value = 9, title = "合同开始时间")
    private String startTimeStr;
    private Date startTime;
    // 合同结束时间
    @ExcelColumn(value = 10, title = "合同结束时间")
    private String endTimeStr;
    private Date endTime;
    // 合同时长
    @ExcelColumn(value = 11, title = "合同时长")
    private Integer lengthOfTime;
    @ExcelColumn(value = 12, title = "文件名称")
    private String fileName;
    @ExcelColumn(value = 13, title = "文件数量")
    private Integer fileNum;
    // 原始文件
    @ExcelColumn(value = 14, title = "合同文件")
    private String  originalFiles;

    // 修订文件
    @ExcelColumn(value = 15, title = "修订版文件")
    private String updatedFiles;

    // 归档文件
    @ExcelColumn(value = 16, title = "归档文件")
    private String archivedFiles;
    @ExcelColumn(value = 17, title = "记录ID")
    private Long id;
    @ExcelColumn(value = 18, title = "申请人")
    private String applicantName;


}
