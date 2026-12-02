package com.semple.manager.base.vo.resp;

import lombok.Data;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * @author zengzhewen
 * @date 2025/1/1 18:37
 * @description: 执行导出返回
 */
@Data
public class ExportRespVO {

    /**
     * 导出记录数
     */
    private Long total;

    /**
     * 导出excel
     */
    private Workbook workbook;
}
