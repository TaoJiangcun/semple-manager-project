package com.semple.manager.base.vo.req;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @author feilong
 * @date 2025年07月02日 18:28
 * @description
 */
@Data
public class AddCorporateConfigReqVo {
    /**
     *
     * 公司配置类型管理ID
     */
    @NotNull(message = "公司配置类型名称不可为空")
    private String corporateConfigTypeName;
    private Long corporateId;
    /**
     * 配置信息，使用时需要转成JSON
     */
    @NotBlank(message = "配置信息不可为空")
    private String config;
}
