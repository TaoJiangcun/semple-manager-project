package com.semple.manager.base.vo.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


/**
 * @author longfei
 * @classname ImportAdvertiserExcelReqVo
 * @date 2024-10-08 16:02
 * @description
 */
@Data
public class ImportAdvertiserExcelReqVo {
    @NotBlank(message = "文件名不可为空")
    private String fileName;

    private Integer agentType;
}
