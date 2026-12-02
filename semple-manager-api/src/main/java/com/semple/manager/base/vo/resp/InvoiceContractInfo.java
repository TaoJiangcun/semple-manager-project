package com.semple.manager.base.vo.resp;

import lombok.Data;

/**
 * @author feilong
 * @date 2025年12月08日 16:58
 * @description
 */
@Data
public class InvoiceContractInfo {
    // 合同状态
    private Integer contractStatus;
    private String contractStatusDesc;
    // 合同归档文件
    private String archivedFiles;
}
