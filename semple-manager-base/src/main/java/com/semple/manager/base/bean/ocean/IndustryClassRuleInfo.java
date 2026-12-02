package com.semple.manager.base.bean.ocean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * packageName com.semple.manager.base.bean
 *
 * @author feilong
 * @version JDK 8
 * @className IndustryClassRuleInfo
 * @date 2024/7/26
 * @description 行业分类规则信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndustryClassRuleInfo extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 第一级行业id
    @NotNull(message = "第一级行业不能为空")
    private Long firstIndustryId;

    // 第二级行业id
    @NotNull(message = "第二级行业不能为空")
    private Long secondIndustryId;

    // 投放形式id
    @NotNull(message = "投放形式不能为空")
    private Long distributionModeId;

    // 行业分类id
    private Long industryClassId;

}
