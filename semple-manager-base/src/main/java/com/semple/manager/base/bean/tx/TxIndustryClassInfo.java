package com.semple.manager.base.bean.tx;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @author feilong
 * @date 2025年08月11日 14:46
 * @description 腾讯行业分类信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TxIndustryClassInfo extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 代理商id
    @NotNull(message = "代理商不能为空")
    private Long agentId;
    // 行业分类名称
    @NotBlank(message = "行业分类名称不能为空")
    private String industryClassName;
}
