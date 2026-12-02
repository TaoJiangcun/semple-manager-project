package com.semple.manager.base.bean.xhs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.semple.manager.base.bean.ocean.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author feilong
 * @date 2025年09月02日 15:26
 * @description 小红书行业分类信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class XhsIndustryInfo extends BaseEntity {

    // 行业id
    @TableId(type = IdType.NONE)
    private String taxonomyId;

    // 行业名称
    private String taxonomyName;

    // 行业层级
    private Integer taxonomyLevel;
    // 父级行业id
    private String parentTaxonomyId;
}
